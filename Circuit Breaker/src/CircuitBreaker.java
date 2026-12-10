import java.util.concurrent.atomic.AtomicInteger;

public class CircuitBreaker {

    private int failedRequestsThreshold = 3;
    private int successRequestsThreshold = 3;
    private long timeout = 5000;

    private enum State {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    private State state = State.CLOSED;
    private AtomicInteger failedRequests = new AtomicInteger(0);
    private AtomicInteger successRequests = new AtomicInteger(0);
    private long lastFailureTime = 0;

    public boolean isServiceAvailable(){
        return switch(state){
            case CLOSED, HALF_OPEN -> true;
            case OPEN -> {
                boolean timeoutElapsed =
                        System.currentTimeMillis() - lastFailureTime >= timeout;

                if (timeoutElapsed) {
                    state = State.HALF_OPEN;
                }

                yield timeoutElapsed;
            }
        };
    }

    public void recordFailureRequests(){
        failedRequests.incrementAndGet();
        if(failedRequests.get() >= failedRequestsThreshold){
            state = State.OPEN;
        }
        lastFailureTime = System.currentTimeMillis();
    }

    public void recordSuccessRequests(){
        if(state == State.HALF_OPEN ){
            successRequests.incrementAndGet();
            if(successRequests.get() >= successRequestsThreshold){
                state = State.CLOSED;
                successRequests.set(0);
                failedRequests.set(0);
            }

        }
    }


    public static void main(String[] args){
        CircuitBreaker circuitBreaker = new CircuitBreaker();

        // Simulating the service calls
        for (int i = 0; i < 10; i++) {
            if (circuitBreaker.isServiceAvailable()) {
                System.out.println("Calling service...");

                // Simulate failure or success
                if (i % 2 == 0) {
                    System.out.println("Service call failed!");
                    circuitBreaker.recordFailureRequests();
                } else {
                    System.out.println("Service call succeeded!");
                    circuitBreaker.recordSuccessRequests();
                }
            }
            else {
                System.out.println("Service is temporarily unavailable (Open state)");
            }

            try {
                Thread.sleep(1000); // Simulating 1 second delay between calls
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

}
