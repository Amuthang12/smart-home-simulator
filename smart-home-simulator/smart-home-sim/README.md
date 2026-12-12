# Smart Home Automation Simulator (Java)

A console application that simulates a smart home: rooms, devices, sensors,
automation rules, scheduling, energy tracking, and save/load. Built to show
core OOP concepts in a realistic domain. Requires Java 17+.

## Run
```
mkdir -p out && javac -d out $(find src -name "*.java")
java -cp out smarthome.Main
```

## Try this
1. `5` -> `temp1` -> `32`  : the fan turns on automatically (rule: temp > 30)
2. `5` -> `temp1` -> `36`  : the AC turns on too
3. `9` -> `fan1`, then `2` -> `fan1` : DeviceOfflineException is handled gracefully
4. `3` -> `fan1` -> `9`    : InvalidSettingException (speed must be 1-5)
5. `8` -> `light2` -> `on` -> `5` : scheduled action fires in the background
6. `12` then restart and `13` : state, sensors and rules are restored

## OOP concepts used
| Concept | Where |
|---|---|
| Abstraction | `Device` (abstract), `AbstractSensor` |
| Inheritance | `Light`, `Fan`, `AirConditioner`, `DoorLock` extend `Device` |
| Polymorphism | `getStatus()`, `getPowerWatts()`, `Action.applyTo(Controllable)` |
| Encapsulation | private fields, validated setters, unmodifiable collection views |
| Interfaces | `Controllable`, `Adjustable`, `Sensor`, `SensorListener` |
| Composition | `Home` -> `Room` -> `Device`; `Home` -> `Sensor`, `Rule` |
| Enums with behaviour | `Operator`, `Action` |
| Custom exceptions | `SmartHomeException` hierarchy |
| Collections / Streams | `LinkedHashMap`, `List`, `Optional`, stream sum/find |
| Concurrency | `Scheduler` uses `ScheduledExecutorService` |
| File I/O | `HomeStorage` (java.nio) |

## Design patterns
- **Observer**: `AbstractSensor` (subject) notifies `RuleEngine` (observer)
- **Singleton**: `EventLogger`
- **Factory**: `DeviceFactory`
- **Template method**: `Device.turnOn()/turnOff()` handle checks + logging

## Ideas to extend
- JavaFX/Swing GUI
- Drive a real ESP32/ESP8266 over serial or MQTT inside `Device.turnOn()`
- User roles (Admin/Guest), JUnit tests, JSON persistence
