import java.nio.file.*;
import java.util.*;

class Signal {
    record Alert(String machine, long opened, Long cleared) {
        public String toString() {
            return machine + " opened=" + opened + " cleared=" + (cleared == null ? "ACTIVE" : cleared);
        }
    }
    static class State {
        long last = -1;
        int streak;
        Long opened;
    }

    static List<Alert> replay(List<String> rows) {
        Map<String, State> states = new TreeMap<>();
        List<Alert> incidents = new ArrayList<>();
        for (String row : rows) {
            String[] fields = row.split(",", -1);
            if (fields.length != 3 || fields[1].isBlank()) throw new IllegalArgumentException(row);
            long minute = Long.parseLong(fields[0]);
            String id = fields[1];
            double temp = Double.parseDouble(fields[2]);
            State s = states.computeIfAbsent(id, k -> new State());
            if (minute <= s.last || !Double.isFinite(temp)) throw new IllegalArgumentException(row);
            if (minute != s.last + 1) s.streak = 0;
            s.last = minute;
            if (s.opened == null) {
                s.streak = temp >= 80 ? s.streak + 1 : 0;
                if (s.streak == 3) {
                    s.opened = minute;
                    s.streak = 0;
                }
            } else {
                s.streak = temp <= 75 ? s.streak + 1 : 0;
                if (s.streak == 2) {
                    incidents.add(new Alert(id, s.opened, minute));
                    s.opened = null;
                    s.streak = 0;
                }
            }
        }
        states.forEach((id,s) -> {
            if (s.opened != null) incidents.add(new Alert(id, s.opened, null));
        });
        incidents.sort(Comparator.comparingLong(Alert::opened).thenComparing(Alert::machine));
        return incidents;
    }

    public static void main(String[] args) throws Exception {
        replay(Files.readAllLines(Path.of(args[0]))).forEach(System.out::println);
    }
}
