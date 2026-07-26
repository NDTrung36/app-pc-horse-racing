Data Contract
1. Purpose

This document defines the official data contract shared between:

Frontend PC App (Crawler)
Retrofit API
Spring Boot Backend

It is the single source of truth for every entity exchanged between the crawler and backend.

This document does not describe:

HTML parsing
Selenium
Database schema implementation
UI

Those belong to other documents.

2. Design Principles
   2.1 Backend owns persistence

Crawler only discovers information.

Backend owns:

UPSERT
FK resolution
Transactions
Database consistency

As defined in the Development Plan, crawler discovery order and backend persistence order are intentionally different, with reconciliation performed by the backend service layer.

2.2 Model == DTO

Current project intentionally uses:

Model

↓

Retrofit JSON

↓

Backend DTO

No converter layer exists yet.

This is intentional.

2.3 Natural Key

Every entity has

internal id

+

business id

Business id

Example

horseId

trainerId

ownerId

raceId

is the identity exchanged between systems.

3. Entity Overview
   Entity	Source	API	DB
   Calendar	Calendar page	❌	❌
   Race	Race Detail page	/race/save	race
   RaceDetail	Race Result table	/race-detail/save	race_detail
   Horse	Horse Detail page	/horse/save	horse
   Trainer	Trainer Detail page	/trainer/save	trainer
   Owner	Horse Detail page	/owner/save	owner
   Breeder	Horse Detail page	/breeder/save	breeder
   Jockey	Jockey Detail page	/jockey/save	jockey
4. Entity Contracts
   Horse
   Responsibility

Represents one horse profile.

Identifier
horseId
Source

Horse Detail Page

Required Fields
Field	Required	Why
horseId	✔	Natural key
horseName	✔	Business identity
Optional Fields

Birthday

Sex

OwnerId

TrainerId

BreederId

...

Cross References
Trainer

Owner

Breeder

These references are IDs only.

The backend resolves relationships.

Trainer
Responsibility

Represents trainer profile.

Identifier
trainerId
Source

Trainer Detail Page

Required

TrainerId

Name

Optional

Birthday

Birthplace

DebutYear

...

Owner

Responsibility

Represents horse owner.

Identifier

ownerId
Breeder

Responsibility

Represents breeder.

Identifier

breederId
Jockey

Responsibility

Represents jockey.

Identifier

jockeyId
Race

Responsibility

One race.

Identifier

raceId
RaceDetail

Responsibility

One horse result inside one race.

Unlike Race,

RaceDetail is not

the race itself.

It is

Race

↓

Horse Result

The current frontend contract consists of exactly 22 fields, with specific typing rules (numeric codes vs. strings, optional IDs, etc.).

5. Cross Entity Relationships
   Breeder
   │
   ▼
   Horse
   ▲   ▲
   │   │
   │   └──────── Trainer
   │
   └──────── Owner

Horse
│
▼
RaceDetail
▲
│
Race

Jockey
│
▼
RaceDetail
6. Discovery Order

Crawler discovers

Calendar

↓

Race List

↓

Race Detail

↓

Horse

↓

Trainer

↓

Owner

↓

Jockey

↓

Breeder
7. Persistence Order

Backend persists

Breeder

↓

Owner

↓

Trainer

↓

Horse

↓

Jockey

↓

Race

↓

RaceDetail

This order follows FK dependencies and is intentionally different from crawler discovery.

8. Ownership Matrix
   Field	Owned By
   horseName	Horse
   trainerName	Trainer
   ownerName	Owner
   breederName	Breeder
   jockeyName	Jockey
   raceName	Race
   resultTime	RaceDetail

Only the owning entity may update that field.

9. Duplication Policy

Allowed

horseId
trainerId
ownerId

Forbidden

trainerName inside RaceDetail

ownerName inside RaceDetail

horseName inside RaceDetail

Cross-entity names are intentionally resolved through their own entities rather than duplicated in RaceDetail.

10. Null Policy

Null

means

Unknown

or

Not available

Empty String

should not replace null unless explicitly required.

11. Type Policy

Examples

horseId

↓

String

Never Integer.

horseSex

↓

Numeric code

Not localized text.

prizeMoney

↓

String

Backend performs normalization later, as described in the current contract and development plan.

12. Versioning

Whenever a contract changes

must update

Data_Contract.md

↓

Frontend

↓

Backend

Never update code without updating this document.
Mình muốn bổ sung một cải tiến

Mình không khuyến nghị nhét toàn bộ 17–22 field của từng entity trực tiếp vào Data_Contract.md.

Thay vào đó, mình sẽ chia thành:

docs/
├── Data_Contract.md          ← Overview + relationships + principles
└── contracts/
├── Horse.md
├── Trainer.md
├── Owner.md
├── Breeder.md
├── Jockey.md
├── Race.md
└── RaceDetail.md

Trong đó:

Data_Contract.md là bản đồ tổng thể.
Mỗi contracts/*.md là đặc tả chi tiết của một entity, lấy nội dung từ các contract hiện có (Horse.txt, Trainer.txt, …), bổ sung phần WHY (vì sao field tồn tại, entity nào sở hữu field, khi nào được phép cập nhật), chứ không chỉ liệt kê WHAT. Điều này giúp tài liệu dễ bảo trì hơn khi một entity thay đổi mà không ảnh hưởng đến toàn bộ tài liệu hợp đồng dữ liệu.