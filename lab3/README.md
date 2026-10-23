# Лабораторная работа №3 — Приют для животных

REST-сервис для учета животных в приюте, их размещения по вольерам, ведения заявок на усыновление и оформления актов передачи питомцев в семью.

## Предметная модель

- **Вольер (`enclosures`)** — место содержания животных (`id`, `name`, `allowed_animal_types`, `capacity > 0`).
- **Животное (`animals`)** — питомец приюта (`id`, `name`, `species`, `age >= 0`, `placement_status`, `enclosure_id`). Связано с вольером внешним ключом (`ON DELETE SET NULL`). Возможные статусы: `IN_SHELTER`, `ADOPTION_IN_PROGRESS`, `ADOPTED`, `QUARANTINE`.
- **Пользователь (`users`)** — заявитель, волонтер или администратор (`id`, `name`, `email` — уникальный, `phone`, `role`, `created_at`).
- **Заявка на усыновление (`adoption_applications`)** — запрос пользователя на передачу конкретного животного (`id`, `animal_id`, `applicant_id`, `status`, `created_at`). Связана с животным и пользователем (`ON DELETE CASCADE`). Возможные статусы: `SUBMITTED`, `APPROVED`, `REJECTED`, `COMPLETED`, `REJECTED_QUARANTINE`.
- **Акт передачи (`animal_handover_records`)** — документ передачи животного по одобренной заявке (`id`, `application_id`, `preparation_date`, `confirmation_date`, `status`). Связан с заявкой (`ON DELETE CASCADE`). Возможные статусы: `PREPARED`, `CONFIRMED`, `CANCELLED`.

## CRUD-операции

Для всех пяти сущностей реализованы базовые операции просмотра, создания, частичного обновления и удаления через PostgreSQL:
- `/api/enclosures`
- `/api/animals`
- `/api/users`
- `/api/adoption-applications`
- `/api/animal-handover-records`

## Бизнес-операции

1. **Заселение животного в вольер** (`POST /api/operations/assign-enclosure/{animalId}/{enclosureId}`)  
   Затрагивает `Animal` и `Enclosure`. Проверяет, что животное не усыновлено (`ADOPTED`), не на карантине (`QUARANTINE`), не забронировано (`ADOPTION_IN_PROGRESS`) и еще не находится в этом вольере, его вид входит в допустимые виды вольера и в вольере есть свободные места. Назначает вольер и выставляет статус `IN_SHELTER`.
2. **Подача заявки на усыновление** (`POST /api/operations/submit-application/{animalId}/{applicantId}`)  
   Затрагивает `AdoptionApplication`, `Animal` и `User`. Доступна только для животного в статусе `IN_SHELTER` при отсутствии у заявителя другой активной заявки (`SUBMITTED` / `APPROVED`) на это же животное. Бронирует животное (`ADOPTION_IN_PROGRESS`) и создает заявку в статусе `SUBMITTED`.
3. **Одобрение заявки и подготовка акта передачи** (`POST /api/operations/approve-application/{applicationId}`)  
   Затрагивает `AdoptionApplication` и `AnimalHandoverRecord`. Доступна только для заявки в статусе `SUBMITTED`. Переводит заявку в `APPROVED` и создает акт передачи в статусе `PREPARED`.
4. **Подтверждение передачи животного** (`POST /api/operations/confirm-handover/{recordId}`)  
   Затрагивает `AnimalHandoverRecord`, `AdoptionApplication`, `Animal` и `Enclosure`. Доступна только для акта в статусе `PREPARED` и связанной заявки в статусе `APPROVED`. Переводит акт в `CONFIRMED` с фиксацией времени передачи, закрывает заявку (`COMPLETED`), переводит животное в `ADOPTED` и освобождает место в вольере (`enclosure_id = null`).
5. **Перевод животного на карантин** (`POST /api/operations/quarantine-animal/{animalId}`)  
   Затрагивает `Animal`, `AdoptionApplication` и `AnimalHandoverRecord`. Недопустима для уже усыновленного (`ADOPTED`) или уже изолированного (`QUARANTINE`) животного. Переводит животное в `QUARANTINE`, выселяет из вольера, отклоняет все его активные заявки (`SUBMITTED` и `APPROVED` -> `REJECTED_QUARANTINE`) и отменяет подготовленные по ним акты передачи (`PREPARED` -> `CANCELLED`).
