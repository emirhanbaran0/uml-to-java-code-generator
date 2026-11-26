# UML to Java Generator

A Java 21 tool that converts XML-based UML class models into Java source files, with model validation, type mapping, and inheritance support.

The generator reads a custom XML model, validates it, and writes one `.java` file per class. The included vehicle example generates `Vehicle`, `Car`, and `ElectricCar`.

## Features

- Parse classes and attributes from XML.
- Generate public Java classes with optional single inheritance.
- Generate fields with `public`, `protected`, `private`, or package visibility.
- Default omitted or blank attribute visibility to `private`.
- Map supported UML types to Java types.
- Reject missing attribute types, unsupported types, invalid identifiers, invalid visibility, and duplicate class names.
- Keep parsing, validation, and generation in separate components.

## Requirements

- JDK 21, with `java` available on your PATH.
- Maven, or the included Maven wrapper.

## Build and run

Run these commands from the project root on Windows:

```powershell
.\mvnw.cmd compile
java -cp target/classes com.emirhanbaran.umltojavagenerator.uml.Main
```

On macOS or Linux:

```sh
./mvnw compile
java -cp target/classes com.emirhanbaran.umltojavagenerator.uml.Main
```

If Maven is installed, `mvn compile` can replace the wrapper command.

The entry point loads `src/main/resources/vehicle-model.xml` from the classpath and writes source files to `generated/` relative to the working directory:

```text
generated/
  Vehicle.java
  Car.java
  ElectricCar.java
```

Each written file is reported in the console. Existing files with the same names are overwritten; unrelated files in the output directory remain in place.

To generate a different model, edit `src/main/resources/vehicle-model.xml` and run the compile and execution commands again. Input and output paths are currently configured in `uml/Main.java`; command-line arguments are not used.

## XML model format

The input uses the project's custom XML format:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<model name="VehicleSystem">
    <class name="Vehicle">
        <attribute name="speed" type="Real" visibility="protected"/>
        <attribute name="brand" type="String" visibility="protected"/>
    </class>
    <class name="Car" extends="Vehicle">
        <attribute name="numberOfDoors" type="Integer" visibility="private"/>
        <attribute name="automatic" type="Boolean" visibility="private"/>
    </class>
</model>
```

Use `<model>` as the root, direct `<class>` children for classes, and direct `<attribute>` children within each class. The optional `extends` attribute names the superclass. Use `visibility="package"` for a field without a Java access modifier.

| UML type | Java type |
| --- | --- |
| `Integer` | `int` |
| `Real` | `double` |
| `Boolean` | `boolean` |
| `String` | `String` |

Type and visibility values are case-sensitive. The example generates this `Car.java`:

```java
public class Car extends Vehicle {
    private int numberOfDoors;
    private boolean automatic;
}
```

## Project structure

Source packages are under `src/main/java/com/emirhanbaran/umltojavagenerator/uml/`:

| Component | Responsibility |
| --- | --- |
| `Main.java` | Configure the pipeline, load the sample, and write files |
| `model/` | Represent models, classes, and attributes using records |
| `parser/` | Parse XML into the model |
| `validation/` | Apply validation rules and collect issues |
| `generator/` | Map types and produce Java source |
| `service/` | Validate the model and coordinate generation |
| `exception/` | Report parsing and generation failures |

Additional validation rules implement `ValidationRule` and are registered with `ValidationEngine`. Alternative generators implement `CodeGenerator`.

## Current scope

The generator produces class declarations and fields. It does not currently generate methods, constructors, accessors, packages, interfaces, associations, or collection types. The XML format is custom and does not support importing general UML/XMI exports. Superclass existence and inheritance cycles are not validated.

## Tests

The Maven configuration includes JUnit Jupiter. However, the existing `UmlToJavaGeneratorApplicationTests` imports Spring Boot test classes while the POM has no Spring Boot dependencies. The test suite needs to be updated before `mvn test` can succeed. The `compile` command above compiles production sources only.
