public class LeakyBucket {
    public static void main(String[] args) {
        int bucketCapacity = 10; 
        int outputRate = 3;      
        int currentWater = 0;    

        int[] incomingPackets = {4, 2, 10, 1, 3, 0};

        System.out.println("Bucket Capacity: " + bucketCapacity);
        System.out.println("Constant Output Rate: " + outputRate);
        System.out.println("--------------------------------------------------");

        for (int i = 0; i < incomingPackets.length; i++) {
            int arrived = incomingPackets[i];
            System.out.println("Time Tick " + (i + 1) + ": " + arrived + " packets arrive.");

            if (arrived + currentWater > bucketCapacity) {
                int dropped = (arrived + currentWater) - bucketCapacity;
                System.out.println("  -> Bucket Overflow! Dropped " + dropped + " packets.");
                currentWater = bucketCapacity;
            } else {
                currentWater += arrived;
                System.out.println("  -> Accepted " + arrived + " packets. Bucket level: " + currentWater);
            }

            if (currentWater > 0) {
                int sent = Math.min(currentWater, outputRate);
                currentWater -= sent;
                System.out.println("  -> Transmitted " + sent + " packets. Remaining in bucket: " + currentWater);
            } else {
                System.out.println("  -> Bucket is empty. 0 packets transmitted.");
            }
            System.out.println("--------------------------------------------------");
        }
    }
}