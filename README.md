## Інструкція із запуску

### Docker
1. Склонуйте репозиторій:
```
git clone https://github.com/yevheniigoman/university_isd_labs
```
2. Побудуйте Docker образ:
```
docker build -t running-tracker .
```
3. Запустіть Docker контейнер:
```
docker run --name running -p 8080:8080 running-tracker
```

### Windows / Linux / MacOS
1. Встановіть Java ( >= 25).
2. Перевірте, що Java встановлена. Для цього виконайте команду:
```
java --version
```
Якщо Ви побачите приблизно такий результат, це означає, що Java встановлена:
```
openjdk 25.0.2 2026-01-20
OpenJDK Runtime Environment (build 25.0.2+10-69)
OpenJDK 64-Bit Server VM (build 25.0.2+10-69, mixed mode, sharing)
```
3. Склонуйте репозиторій:
```
git clone https://github.com/yevheniigoman/university_isd_labs
```
4. Виконайте команду для запуску:
#### Для Linux/MacOS:
```
./mvnw spring-boot:run
```
#### Для Windows:
```
.\mvnw.cmd spring-boot:run
```

Для запуску тестів виконайте команду:
#### Для Linux/MacOS:
```
./mvnw test
```
#### Для Windows:
```
.\mvnw.cmd test
```