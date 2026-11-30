afplib
======

Java library for reading and writing AFP (Advanced Function Presentation) files.
See https://en.wikipedia.org/wiki/Advanced_Function_Presentation

This project started as a fork of [the original afplib](https://github.com/yan74/afplib)
by Yan Hackl-Feldbusch. It retains the low-level AFP API while modernizing the build
and object model.

afplib provides a low level API to transform AFP files, i.e. structured fields, triplets, ... into JAVA objects and vice
versa. To make use of it you need to know MO:DCA
(see http://afpcinc.org/wp-content/uploads/2016/08/MODCA-Reference-Mixed-Object-Document-Content-Architecture-Reference.pdf).
The AFP object model uses plain Java classes and collections.

### Changes from the original

- Java 21 is the minimum supported version.
- The build uses Gradle instead of Maven.
- Packages were renamed from `org.afplib` to `com.dua3.afp.lib` and related `com.dua3.afp` packages.
- The Eclipse Modeling Framework (EMF) dependency was removed. EMF types in the API were replaced by plain Java model
  classes and collections, so code using the original EMF API needs to be adapted.
- Other dependencies, including Apache Commons Lang 3, were removed. The library still uses the Log4j API.
- Java module declarations were added, including `com.dua3.afp.lib` and `com.dua3.afp.samples`.
- JSpecify annotations mark packages and modules as non-null by default, with `@Nullable` for optional values. Generated
  model scalar properties can be null until set; their collection getters return non-null lists.
- The Cabe Gradle plugin adds runtime checks for non-null parameters based on those annotations.

AI was used for some of the refactorings.

Original project home: http://afplib.org

##### BEGIN Advertisement

The original afplib is also the base for a commercial product its author built: https://afpworx.com, an analyzing tool
for AFP files.
If you want to understand how your AFP is structured give it a shot - Free trials are available on the website.

##### END Advertisement

How to get started
------------------

The project requires JDK 21 or newer. Build the library, samples, and `HelloWorld` example with:

```sh
./gradlew build
```

To use a locally built copy in another project, first publish it to your local Maven repository:

```sh
./gradlew :com.dua3.afp.lib:publishToMavenLocal
```

Then add the repository and dependency to the consuming Gradle project. Replace
`<version>` with the `project` version in `gradle/libs.versions.toml`:

```groovy
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    implementation 'com.dua3.afp:afplib:<version>'
}
```

For a modular Java application, add `requires com.dua3.afp.lib;` to its `module-info.java`.

Releasing to Maven Central
--------------------------

CI builds and tests on Linux and Windows with Java 21 and 25. A push of a tag
matching the project version, such as `v0.1.0`, deploys the library after all
builds pass. Snapshot versions are deployed to the Central Portal snapshot
repository. Other versions are deployed to Maven Central.

Configure the GitHub repository secrets `SONATYPE_USERNAME` and
`SONATYPE_PASSWORD` with a Central Portal user token, and
`JRELEASER_GPG_PUBLIC_KEY`, `JRELEASER_GPG_SECRET_KEY`, and
`JRELEASER_GPG_PASSPHRASE` with an ASCII-armored signing key and its passphrase.
The signing public key must be published to a public key server, and the
`com.dua3.afp` namespace must be registered with the Central Portal account.

Create a Hello World App

```java
import java.io.FileOutputStream;
import java.io.IOException;

import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.BDT;
import com.dua3.afp.lib.afplib.Comment;
import com.dua3.afp.lib.afplib.EDT;
import com.dua3.afp.lib.io.AfpOutputStream;


public class HelloWorld {

    public static void main(String[] args) {
        try (AfpOutputStream aout = new AfpOutputStream(new FileOutputStream("hello.afp"))) {

            BDT bdt = AfplibFactory.INSTANCE.createBDT();
            bdt.setDocName("HELLOWLD");
            Comment comment = AfplibFactory.INSTANCE.createComment();
            comment.setComment("My first AFPLib Program");
            bdt.getTriplets().add(comment);

            aout.writeStructuredField(bdt);

            EDT edt = AfplibFactory.INSTANCE.createEDT();
            edt.setDocName("HELLOWLD");
            aout.writeStructuredField(edt);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
```

Overview
--------

Have a look on the definition of Begin Document (BDT) - MOD:CA reference page 128:
![BDT](com.dua3.afp.lib/docs/BDT-Definition.png)

and afplib's representation of it:

```java
...
BDT bdt = new BDT();
bdt.setDocName("HELLOWLD");
String name = bdt.getDocName();
Integer reserved = bdt.getReserved();
List<Triplet> triplets = bdt.getTriplets();
```

afplib frees you from creating the structured field introducer (ID, calculating structured field length), and knowing
which attributes at what position and length a structured field has.

Consider e.g. following file:

5A002BD3A8A8000000C8C5D3D3D6E6D3C400001965D4A840868999A2A340C1C6D7D3898240D79996879981945A0010D3A9A8000001C8C5D3D3D6E6D3C4

or broken down:

| hex code                                                             | description                      |
|----------------------------------------------------------------------|----------------------------------|
| 5A 00 2B                                                             | magic byte (5a) and length       |
| D3 A8 A8 00 00 00                                                    | id (BDT) and flags               |
| C8 C5 D3 D3 D6 E6 D3 C4 00 00                                        | DocName = HELLOWLD (EBCDIC)      |
| 19 65                                                                | Triplet Length and ID (Comment)  |
| D4 A8 40 86 89 99 A2 A3 40 C1 C6 D7 D3 89 82 40 D7 99 96 87 99 81 94 | My first AFPLib Program (EBCDIC) |
| 5A 00 10                                                             | magic byte and length            |
| D3 A9 A8 00 00 01                                                    | id (EDT) and flags               |
| C8 C5 D3 D3 D6 E6 D3 C4                                              | DocName = HELLOWLD (EBCDIC)      |

afplib transforms this binary data into the following:

```java
		try(AfpInputStream ain = new AfpInputStream(new FileInputStream("hello.afp"))) {
			
			BDT bdt = (BDT) ain.readStructuredField();
			EDT edt = (EDT) ain.readStructuredField();
			
			System.out.println(bdt.getDocName());
			System.out.println(bdt.getReserved());
			System.out.println(bdt.getTriplets().size());
			System.out.println(((Comment)bdt.getTriplets().get(0)).getComment());

			System.out.println(edt.getDocName());
			
		} catch (IOException e) {
			e.printStackTrace();
		}
```

Output:

```bash
HELLOWLD                # System.out.println(bdt.getDocName());
0                       # System.out.println(bdt.getReserved());
1                       # System.out.println(bdt.getTriplets().size());
My first AFPLib Program # System.out.println(((Comment)bdt.getTriplets().get(0)).getComment());
HELLOWLD                # System.out.println(edt.getDocName());
```

## Working on the model

Edit [the Java model schema](com.dua3.afp.generator/src/model/afp-java-model.xml)
to change the generated classes, enums, or factory methods. Gradle generates
the sources as part of the library build. You can run just the generator with
`./gradlew :com.dua3.afp.lib:generateAfpModel`. It uses the JDK XML parser and writes to
`com.dua3.afp.lib/build/generated/sources/afpModel/java`.

AFP byte layouts live
in [StructuredFieldFactory.java](com.dua3.afp.lib/src/main/java/com/dua3/afp/lib/io/StructuredFieldFactory.java).
Update the reader and writer there when changing the format of a field.

To construct model objects, use a constructor, a factory method, or
`AfpBuilder.of(BDT::new).with(BDT::setDocName, "HELLOWLD").build()`.
Collection getters return mutable Java lists. Adding an object to a new
parent moves it out of the old parent's list. Use `contents()`, `attributes()`,
`deepCopy()`, and `sameContent()` for traversal, inspection, copying, and
structural comparison.
