1.Name of project: task-tracker-api

2.Launch of project:
docker compose up --build

3.Stop and remove services:
docker-compose down

4 Build maven project and run without docker:
mvn clean install
mvn spring-boot:run

5.Install Redis (if without docker-compose): 
docker run -d --name redis -p 6379:6379 redis

6.Port of the project:
http://localhost:8081

7.Names/passwords/emails/roles of users in database:
7.1.Anna/password/anna@mail.com/TASK_CREATOR
7.2.Denis/password/den@mail.com/TASK_CREATOR
7.3.Clara/password/clara@mail.com/TASK_EXECUTOR
7.4.Bob/password/bob@mail.com/TASK_EXECUTOR
7.5.Inna/password/inna@mail.com/TASK_EXECUTOR

8.Configuration: resources/application.yaml
9.Database migration: resources/db/migration
10.Documentation: resources/static/openapi.yaml
11.Swagger: http://localhost:8081/task-tracker-api/swagger-ui/index.html

12.Database PostgreSQL connection:
Name: tasktrackerdb
User: test
Password: test
Port: 5432

13.Rest controllers:
UserController:
registration(POST): http://localhost:8081/api/v1/users/signup + body;
authentication(POST): http://localhost:8081/api/v1/users/signin + body
changeRole(PUT): http://localhost:8081/api/v1/users/{userId}/change-role?newRole=

TaskController:  
create(POST): http://localhost:8081/api/v1/tasks + body  
update(PUT): http://localhost:8081/api/v1/tasks/{taskId} + body  
delete(DELETE): http://localhost:8081/api/v1/tasks/{taskId}  
getAll(GET): http://localhost:8081/api/v1/tasks?page=&size=&sortBy=&direction=  
getMyTasks(GET): http://localhost:8081/api/v1/tasks/my?page=&size=&sortBy=&direction=  
getById(GET): http://localhost:8081/api/v1/tasks/{taskId}  
changeStatus(PATCH): http://localhost:8081/api/v1/tasks/{taskId}/change-status?status=
