# 🔥 Development Setup with Hot Reload

This setup provides **nodemon-like** auto-reload functionality for the Spring Boot microservices.

## 🚀 Quick Start

### Start All Services with Hot Reload
```bash
./start-dev.sh
```

### Stop All Services
```bash
./stop-dev.sh
```

### Watch Files (Optional Enhanced Watching)
```bash
./watch-and-reload.sh
```

## ⚡ Hot Reload Features

### ✅ **Spring Boot DevTools** (Automatic)
- **Java files**: Automatic restart when modified
- **Resources**: Automatic reload without restart
- **Configuration files**: Automatic restart when modified
- **Static files**: Live reload without restart

### 🔄 **What Triggers Restart:**
- Changing Java classes (controllers, services, entities)
- Modifying `application.yml` or `application.properties`
- Adding/removing dependencies in `pom.xml`

### 📁 **What Triggers Live Reload Only:**
- Static resources (`/static`, `/public`)
- Templates (`/templates`)
- CSS, JS, HTML files

## 🛠️ Development Profiles

Services run with `dev` profile automatically:
- Enhanced logging (DEBUG level)
- SQL query logging
- ANSI colored output
- DevTools enabled
- LiveReload enabled

## 📊 Service URLs

| Service | URL | Port |
|---------|-----|------|
| API Gateway | http://localhost:8080 | 8080 |
| User Service | http://localhost:8081 | 8081 |
| Post Service | http://localhost:8082 | 8082 |
| Chat Service | http://localhost:8083 | 8083 |
| Feed Service | http://localhost:8084 | 8084 |
| Monitoring | http://localhost:8085 | 8085 |
| Eureka | http://localhost:8761 | 8761 |

## 📋 Monitoring & Logs

### View Real-time Logs
```bash
# All services
tail -f logs/*.log

# Specific service
tail -f logs/user-service.log
```

### Check Service Status
```bash
ps aux | grep spring-boot:run
```

### View Process IDs
```bash
cat logs/*.pid
```

## 🔧 Manual Service Management

### Start Individual Service
```bash
cd microservices/user-service
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Restart Service After Major Changes
```bash
# Kill specific service
kill $(cat logs/user-service.pid)

# Restart it
cd microservices/user-service
nohup mvn spring-boot:run -Dspring-boot.run.profiles=dev > ../../logs/user-service.log 2>&1 &
echo $! > ../../logs/user-service.pid
```

## 💡 Development Tips

### 1. **IDE Integration**
- **IntelliJ IDEA**: Enable "Build project automatically" in Settings
- **VS Code**: Install Spring Boot Extension Pack
- **Eclipse**: Use Spring Tools Suite (STS)

### 2. **Fast Restart Tips**
- Keep classes small and focused
- Use `@Component` scan optimization
- Avoid heavy initialization in `@PostConstruct`

### 3. **LiveReload Browser Extension**
Install browser extension for automatic page refresh:
- Chrome: LiveReload extension
- Firefox: LiveReload add-on

### 4. **Memory Optimization**
```bash
# If running low on memory, start fewer services:
export MAVEN_OPTS="-Xmx512m -Xms256m"
```

## 🔍 Troubleshooting

### Port Already in Use
```bash
# Find process using port
lsof -i :8081

# Kill process
kill -9 <PID>
```

### DevTools Not Working
1. Check if dependency is added to `pom.xml`
2. Ensure IDE has auto-build enabled
3. Verify `dev` profile is active

### Slow Restart
- Clear Maven cache: `rm -rf ~/.m2/repository`
- Use Maven daemon: `mvnd` instead of `mvn`

## 🚨 Production Notes

⚠️ **DevTools is automatically disabled in production:**
- Only active when `spring-boot.run.profiles=dev`
- Excluded from fat JAR when packaged
- No performance impact in production

## 📝 Configuration Files

### Development Profile
- `application-dev.yml` - Development-specific settings
- Enhanced logging and debugging
- DevTools configuration

### DevTools Settings
```yaml
spring:
  devtools:
    restart:
      enabled: true
      additional-paths: src/main/java
    livereload:
      enabled: true
```