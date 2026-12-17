
import java.util.Random;

public class Simulation {
    private static final int SIMULATION_MINUTES = 480;
    private static final double ARRIVAL_PROBABILITY = 0.35;
    private static final int MIN_SERVICE_TIME = 3;
    private static final int MAX_SERVICE_TIME = 10;
    private static final int NUM_SERVERS = 3;
    private static final boolean VERBOSE = true;

    private int count = 1;

    private Random random = new Random();

    private MultiQueue multiQueue;
    private SingleQueue singleQueue;

    public Simulation() {
        multiQueue = new MultiQueue(NUM_SERVERS);
        singleQueue = new SingleQueue(NUM_SERVERS);
    }

    public void run() {
        for (int tick = 0; tick < SIMULATION_MINUTES; tick++) {
            processArrivals(tick);
            multiQueue.decSerTime();
            singleQueue.decSerTime();
            processDepartures();
            dispatchCustomers(tick);
            multiQueue.recordBusyMinute();
            singleQueue.recordBusyMinute();
            if (VERBOSE && tick < 30) {
                System.out.println("\nMULTI-QUEUE");
                System.out.println(multiQueue.printstuf(tick));

                System.out.println("\nSINGLE QUEUE");
                System.out.println(singleQueue.printstuf(tick));
            }
        }

        printSummaryStats();
    }

    public void processArrivals(int time) {
        if (random.nextDouble() < ARRIVAL_PROBABILITY) {
            int serviceTime = random.nextInt(MAX_SERVICE_TIME - MIN_SERVICE_TIME + 1) + MIN_SERVICE_TIME;
            Customer c = new Customer(time, serviceTime, count);
            count++;
            multiQueue.push(c);
            singleQueue.push(c);
        }
    }

    public void processDepartures() {
        for (int i = 0; i < NUM_SERVERS; i++) {
            if (multiQueue.isBusy(i) &&
                multiQueue.getCurSerTime(i) <= 0) {
                multiQueue.remove(i);
            }
        }
        singleQueue.processDepartures();
    }

    public void dispatchCustomers(int time) {
        for (int i = 0; i < NUM_SERVERS; i++) {
            multiQueue.dispatch(i, time);
        }
        singleQueue.dispatchCustomers(time);
    }

    public void printSummaryStats() {
        System.out.println("\n");
        System.out.println("480-MINUTE QUEUE SIMULATION");
        System.out.println("Parameters: " + NUM_SERVERS +" Servers Arrival Prob: " + ARRIVAL_PROBABILITY +" Service: " + MIN_SERVICE_TIME +"-" + MAX_SERVICE_TIME + " mins");

        System.out.println("\n--- MULTI-QUEUE RESULTS ---");
        System.out.println("Total Customers Served: " +multiQueue.gettotServed());
        System.out.println("Average Wait Time: "+ multiQueue.getAverageWait() + " minutes");
        System.out.println("Max Wait Time: " +multiQueue.getmaxWait() + " minutes");
        System.out.println("Max Queue Length: " +multiQueue.getMaxQueueLength() + " customers");
        System.out.println("Server Utilization: " + multiQueue.getUtilization(SIMULATION_MINUTES) + "%");
        System.out.println("Customers Remaining: " +multiQueue.getCustomersRemaining());

        System.out.println("\n--- SINGLE SHARED QUEUE RESULTS ---");
        System.out.println("Total Customers Served: " +singleQueue.gettotServed());
        System.out.println("Average Wait Time: "+ singleQueue.getAverageWait() + " minutes");
        System.out.println("Max Wait Time: " +singleQueue.getmaxWait() + " minutes");
        System.out.println("Max Queue Length: " +singleQueue.getMaxQueueLength() + " customers");
        System.out.println("Server Utilization: " + singleQueue.getUtilization(SIMULATION_MINUTES) + "%");
        System.out.println("Customers Remaining: " +singleQueue.getCustomersRemaining());
    }
}
