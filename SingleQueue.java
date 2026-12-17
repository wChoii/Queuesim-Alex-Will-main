
import java.util.*;

public class SingleQueue {
    private int totalStarted;
    private int n;
    private Customer[] serving;
    private int[] curSerTime;
    private Queue<Customer> line;

    private int totalWait;
    private int maxWait;
    private int totServed;
    private int maxQueueLength;
    private int busyMinutes;

    public SingleQueue(int number) {
        n = number;

        serving = new Customer[n];
        curSerTime = new int[n];
        line = new LinkedList<>();
    }

    public int whereOpenTeller() {
        for (int i = 0; i < n; i++) {
            if (serving[i] == null) {
                return i;
            }
        }

        return -1;
    }

    public void push(Customer c) {
        line.add(c);

        maxQueueLength = Math.max(
            maxQueueLength, line.size()
        );
    }

    public void dispatchCustomers(int currentTime) {
        for (int i = 0; i < n; i++) {
            if (serving[i] == null && !line.isEmpty()) {
                Customer c = line.remove();
                int wait = currentTime - c.getArT();
                totalWait += wait;
                totalStarted++;
                if (wait > maxWait) {
                    maxWait = wait;
                }
                totalStarted++;
                serving[i] = c;
                curSerTime[i] = c.getSerT();
            }
        }
    }

    public void decSerTime() {
        for (int i = 0; i < n; i++) {
            if (serving[i] != null) {
                curSerTime[i]--;
            }
        }
    }

    public void processDepartures() {
        for (int i = 0; i < n; i++) {
            if (serving[i] != null && curSerTime[i] <= 0) {
                serving[i] = null;
                curSerTime[i] = 0;
                totServed++;
            }
        }
    }

    public void recordBusyMinute() {
        for (int i = 0; i < n; i++) {
            if (serving[i] != null) {
                busyMinutes++;
            }
        }
    }

    public int gettotServed() {
        return totServed;
    }

    public double getAverageWait() {
        if (totalStarted == 0) return 0;
        return (double) totalWait / totalStarted;
    }

    public int getmaxWait() {
        return maxWait;
    }

    public int getMaxQueueLength() {
        return maxQueueLength;
    }

    public double getUtilization(int simulationMinutes) {
        return (double) busyMinutes /(n * simulationMinutes) * 100;
    }

    public int getCustomersRemaining() {
        int remaining = line.size();
        for (int i = 0; i < n; i++) {
            if (serving[i] != null) {
                remaining++;
            }
        }
        return remaining;
    }

    public String printstuf(int t) {
        StringBuilder str = new StringBuilder("Time: Minute " + t + "\n");
        str.append("Main Line: ");
        if (line.isEmpty()) {
            str.append("empty");
        } else {
            for (Customer c : line) {
                str.append("C" + c.getIndex() + " ");
            }
        }
        str.append("\n");

        for (int i = 0; i < n; i++) {
            str.append("Teller " + i + ": ");
            if (serving[i] == null) {
                str.append("Available");
            } else {
                str.append("Serving C" +serving[i].getIndex() +" (" + curSerTime[i] +"m remaining)");
            }
            str.append("\n");
        }

        str.append("--------------------------------------------");

        return str.toString();
    }
}
