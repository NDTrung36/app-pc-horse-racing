package com.trung.task;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class CrawlExecutionGate {
    // Khóa để bảo vệ truy cập và thay đổi trạng thái
    private final ReentrantLock lock = new ReentrantLock();
    // Condition để các thread chờ hoặc được thông báo khi trạng thái thay đổi
    private final Condition stateChanged = lock.newCondition();
    // Trạng thái hiện tại của tiến trình crawl; volatile để đảm bảo visibility giữa các thread
    private volatile CrawlState state = CrawlState.RUNNING;

    // Thử tạm dừng: chỉ thành công khi đang ở trạng thái RUNNING
    public boolean pause() {
        lock.lock();
        try {
            if (state != CrawlState.RUNNING) {
                return false;
            }
            state = CrawlState.PAUSED;
            // Thông báo tất cả các thread đang chờ trạng thái
            stateChanged.signalAll();
            return true;
        } finally {
            lock.unlock();
        }
    }

    // Thử tiếp tục: chỉ thành công khi đang ở trạng thái PAUSED
    public boolean resume() {
        lock.lock();
        try {
            if (state != CrawlState.PAUSED) {
                return false;
            }
            state = CrawlState.RUNNING;
            stateChanged.signalAll();
            return true;
        } finally {
            lock.unlock();
        }
    }

    // Yêu cầu dừng: chuyển sang STOPPED nếu chưa ở trạng thái kết thúc
    public boolean stop() {
        lock.lock();
        try {
            if (isTerminal(state)) {
                return false;
            }
            state = CrawlState.STOPPED;
            stateChanged.signalAll();
            return true;
        } finally {
            lock.unlock();
        }
    }

    // Nếu đang PAUSED, chờ đến khi trạng thái thay đổi.
    // Trả về false nếu bị interrupt trong khi chờ, hoặc true nếu tiếp tục được (không bị STOPPED).
    public boolean awaitIfPausedOrStopped() {
        lock.lock();
        try {
            while (state == CrawlState.PAUSED) {
                try {
                    stateChanged.await();
                } catch (InterruptedException e) {
                    // Giữ lại trạng thái interrupt và báo lại caller là đã bị gián đoạn
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
            // Nếu sau khi thoát vòng chờ mà trạng thái là STOPPED => không tiếp tục
            return state != CrawlState.STOPPED;
        } finally {
            lock.unlock();
        }
    }

    // Kiểm tra xem đã có yêu cầu dừng hay chưa
    public boolean isStopRequested() {
        return state == CrawlState.STOPPED;
    }

    // Lấy trạng thái hiện tại (đã là volatile nên đọc trực tiếp)
    public CrawlState getState() {
        return state;
    }

    // Đánh dấu hoàn thành nếu chưa bị STOPPED; thông báo các thread đang chờ
    public void markCompleted() {
        lock.lock();
        try {
            if (state != CrawlState.STOPPED) {
                state = CrawlState.COMPLETED;
            }
            stateChanged.signalAll();
        } finally {
            lock.unlock();
        }
    }

    // Đánh dấu lỗi nếu chưa bị STOPPED; thông báo các thread đang chờ
    public void markError() {
        lock.lock();
        try {
            if (state != CrawlState.STOPPED) {
                state = CrawlState.ERROR;
            }
            stateChanged.signalAll();
        } finally {
            lock.unlock();
        }
    }

    // Trạng thái "terminal" là STOPPED, COMPLETED, hoặc ERROR
    private boolean isTerminal(CrawlState value) {
        return value == CrawlState.STOPPED
                || value == CrawlState.COMPLETED
                || value == CrawlState.ERROR;
    }
}