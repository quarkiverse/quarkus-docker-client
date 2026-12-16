<div align="center">

<img src="https://design.jboss.org/quarkus/logo/final/SVG/quarkus_icon_rgb_default.svg" alt="Quarkus" height="100">
&nbsp;&nbsp;&nbsp;<b>+</b>&nbsp;&nbsp;&nbsp;
<img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/docker/docker-original.svg" alt="Docker" height="100">

# Quarkus Docker Client

[![Version](https://img.shields.io/maven-central/v/io.quarkiverse.docker/quarkus-docker-client?logo=apache-maven&style=flat-square)](https://central.sonatype.com/artifact/io.quarkiverse.docker/quarkus-docker-client-parent)

</div>

This extension provides a Quarkus integration with the [Docker Java Client](https://github.com/docker-java/docker-java)
library.

## Usage

Add the following dependency to your project:

```xml

<dependency>
    <groupId>io.quarkiverse.docker</groupId>
    <artifactId>quarkus-docker-client</artifactId>
    <version>0.1.2</version>
</dependency>
```

## Compatibility

| Quarkus Docker Client | Quarkus       | Docker Java | JDK |
|-----------------------|---------------|-------------|-----|
| 1.0.0 (next)          | 4.0.x         | 3.7.1       | 21+ |
| 0.2.0                 | 3.40.x (LTS)  | 3.7.1       | 17+ |
| 0.1.0 – 0.1.2         | 3.37.x        | 3.7.1       | 17+ |
| 0.0.5                 | 3.24.x        | 3.5.2       | 17+ |
| 0.0.4                 | 3.21.x        | 3.4.2       | 17+ |
| 0.0.3                 | 3.15.x (LTS)  | 3.4.2       | 17+ |
