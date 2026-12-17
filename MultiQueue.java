
import java.util.*;

public class MultiQueue {
    private int n;
    private Queue<Customer>[] lines;
    private int[] curSerTime;
    private boolean[] busy;

    private int totWait;
    private int maxWait;
    private int totServed;
    private int totalStarted;
    private int maxQueueLength;
    private int busyMinutes;

    public MultiQueue(int number) {
        n = number;
        @SuppressWarnings("unchecked")
        Queue<Customer>[] temp = (Queue<Customer>[]) new Queue[n];
        lines = temp;
        curSerTime = new int[n];
        busy = new boolean[n];
        for (int i = 0; i < n; i++) {
            lines[i] = new LinkedList<>();
        }
    }

    public int minQueue() {
        int min = 9999;
        int minIndex = 0;
        for (int i = 0; i < n; i++) {
            int waiting = lines[i].size();
            if (busy[i]) {
                waiting--;
            }
            if (waiting < min) {
                min = waiting;
                minIndex = i;
            }
        }

        return minIndex;
    }

    public void push(Customer c) {
        lines[minQueue()].add(c);
        updateMaxQueueLength();
    }

    public void dispatch(int i, int currentTime) {
        if (!busy[i] && !lines[i].isEmpty()) {
            Customer c = lines[i].peek();
            int wait = currentTime - c.getArT();
            totWait += wait;
            totalStarted++;
            if (wait > maxWait) {
                maxWait = wait;
            }
            curSerTime[i] = c.getSerT();
            busy[i] = true;
        }
    }

    public void remove(int i) {
        if (busy[i] && curSerTime[i] <= 0) {
            lines[i].remove();
            busy[i] = false;
            curSerTime[i] = 0;
            totServed++;
        }
    }

    public void decSerTime() {
        for (int i = 0; i < n; i++) {
            if (busy[i]) {
                curSerTime[i]--;
            }
        }
    }

    public void recordBusyMinute() {
        for (int i = 0; i < n; i++) {
            if (busy[i]) {
                busyMinutes++;
            }
        }
    }

    
    private void updateMaxQueueLength() {
        int totWaiting = 0;
        for (int i = 0; i < n; i++) {
            int waiting = lines[i].size();
            if (busy[i]) {
                waiting--;
            }
        totWaiting += waiting;
    }
    maxQueueLength = Math.max(maxQueueLength, totWaiting);
}


    public int getCurSerTime(int i) {
        return curSerTime[i];
    }

    public boolean isBusy(int i) {
        return busy[i];
    }

    public int gettotServed() {
        return totServed;
    }

    public double getAverageWait() {
        if (totalStarted == 0) return 0;
        return (double) totWait / totalStarted;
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
        int remaining = 0;
        for (int i = 0; i < n; i++) {
            remaining += lines[i].size();
        }
        return remaining;
    }

    public String printstuf(int t) {
        StringBuilder string = new StringBuilder("Time: Minute " + t + "\n");

        for (int i = 0; i < n; i++) {
            string.append("Queue " + i + ": ");
            if (lines[i].isEmpty()) {
                string.append("empty");
            } else {
                for (Customer c : lines[i]) {
                    if (busy[i] && c == lines[i].peek()) {
                        string.append("[Serving C" +c.getIndex() + " (" + curSerTime[i] + "m left)]");
                    } else {
                        string.append(" C" + c.getIndex());
                    }
                }
            }

            string.append("\n");
        }

        string.append("--------------------------------------------");

        return string.toString();
    }
}
