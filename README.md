# Shift Signal

A machine sends two high readings, drops offline for a minute, then sends another high reading. Should that count as three consecutive samples? This replay treats missing minutes as gaps in the evidence.

Run the synthetic shift with JDK 17+.

```sh
java Signal.java readings.csv
javac Signal.java SignalTest.java && java SignalTest
```

```text
press opened=2 cleared=6
mill opened=5 cleared=ACTIVE
```

The file has no header. Each row is `minute,machine,temperature` with simple unquoted values. Minutes start at zero or later and must increase strictly within each machine. Different machines may interleave.

| Current state | Evidence | Transition |
| --- | --- | --- |
| Idle | Three consecutive minutes at or above 80 | Open on the third minute |
| Open | Two consecutive minutes at or below 75 | Close on the second minute |
| Either | Missing minute | Reset the streak and keep the state |

The press briefly cools at minute 3. Its reading of 76 at minute 4 interrupts the recovery, so it takes until minute 6 to clear. The mill drops minute 2 and starts its streak over at minute 3.

These thresholds illustrate hysteresis on simulated data. They have no equipment-specific calibration.
