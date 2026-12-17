# Система контроля передачи пациентов СМП

## Требования
- Java 21
- Maven 3.9+
- PostgreSQL

## Запуск
1. Создайте PostgreSQL базу `naujava4`.
2. Настройте `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. Значения по умолчанию для локальной разработки заданы в `application.properties`.
3. Настройте `ADMIN_USERNAME` и `ADMIN_PASSWORD` (пароль не короче 8 символов). Для локальной разработки предусмотрено значение `ChangeMe123!`; измените его перед реальным использованием.
4. Выполните `mvn clean test`, затем `mvn spring-boot:run`.
5. Веб-интерфейс: `http://localhost:8080/login`; Swagger: `http://localhost:8080/swagger-ui/index.html` (только ADMIN).

## REST API
- `/patients`, `/patient-transfers`, `/hospitals`, `/ambulance-teams`, `/medical-staff` — CRUD через Spring Data REST.
- `/custom/patients/findByName?name=...`, `/findByBloodType?bloodType=...`, `/bornBefore?date=YYYY-MM-DD`.
- `/custom/patient-transfers/findByPatientId?patientId=...`, `/findByHospitalName?name=...`, `/findByStatus?status=...`.
- `POST /custom/patient-transfers` — создание передачи по ID пациента, бригады, больницы и медработника.
- `PUT /custom/patient-transfers/{id}`, `DELETE /custom/patient-transfers/{id}`, `GET /custom/patient-transfers/{id}/delay`.
- `POST /custom/patient-transfers/with-new-hospital` — атомарное создание новой больницы и передачи с patientId, ambulanceTeamId и medicalStaffId.
- `POST /custom/reports`, затем `GET /custom/reports/{id}` — асинхронный отчёт.

## Совместимость данных
Существующие строковые поля `patient_id`, `ambulance_number`, `hospital_name` в `patient_transfers` сохранены, чтобы не потерять данные прежней версии. Новые операции с передачами заполняют также внешние связи.

## Запуск через Docker

Для сборки Docker-образа и запуска приложения вместе с PostgreSQL выполните команду в корневой директории проекта:

`docker compose up --build -d`

После успешного запуска приложение будет доступно по адресу:

`http://localhost:8080`

Для проверки состояния контейнеров используйте:

`docker compose ps`

Для остановки приложения выполните:

`docker compose down`
