import java.util.*;
import java.nio.file.*;

class SignalTest {
    public static void main(String[] args) throws Exception {
        var expected = List.of(new Signal.Alert("press", 2, 6L), new Signal.Alert("mill", 5, null));
        if (!Signal.replay(Files.readAllLines(Path.of("readings.csv"))).equals(expected))
            throw new AssertionError("unexpected alerts");
        var gap = List.of("0,x,80","1,x,80","2,x,80","3,x,75","5,x,75");
        if (!Signal.replay(gap).equals(List.of(new Signal.Alert("x",2,null))))
            throw new AssertionError("missing data cleared an alert");
        for (String bad : List.of("0,a,81", "1,a,NaN", "1,,78", "1,a,77,95")) {
            try {
                Signal.replay(List.of("0,a,80", bad));
                throw new AssertionError(bad);
            } catch (IllegalArgumentException expectedError) {}
        }
        System.out.println("Signal replay checks passed");
    }
}
