# Timezone and Date Format Configuration

## Problem with Hardcoded Values

The original code had hardcoded "Asia/Dhaka" timezone which caused several issues:

1. **Poor Maintainability**: Hard to change for different deployments
2. **Not Configurable**: Cannot adapt to different user timezones  
3. **Not Internationalization-friendly**: Fixed to one geographic location
4. **Deployment Issues**: Different environments need different timezones

## Solution: Configurable Timezone

### Environment Variables (Recommended for Production)
```bash
export APP_TIMEZONE="UTC"
export APP_DATE_FORMAT="yyyy-MM-dd HH:mm:ss"
```

### Profile-based Configuration
```bash
# Development (UTC)
java -jar app.jar --spring.profiles.active=dev

# Local Development (Bangladesh time)  
java -jar app.jar --spring.profiles.active=local

# Production (UTC with ISO format)
java -jar app.jar --spring.profiles.active=prod
```

### Available Profiles

#### `application-dev.yaml`
- **Timezone**: UTC
- **Format**: `yyyy-MM-dd HH:mm:ss`
- **GraphiQL**: Enabled
- **SQL Logging**: Enabled

#### `application-prod.yaml`
- **Timezone**: UTC  
- **Format**: `yyyy-MM-dd'T'HH:mm:ss'Z'` (ISO format)
- **GraphiQL**: Disabled
- **SQL Logging**: Disabled

#### `application-local.yaml`
- **Timezone**: Asia/Dhaka
- **Format**: `dd/MM/yyyy HH:mm:ss`
- **GraphiQL**: Enabled
- **SQL Logging**: Enabled

### Docker Configuration
```yaml
version: '3.8'
services:
  app:
    image: graphql-crud:latest
    environment:
      - APP_TIMEZONE=UTC
      - APP_DATE_FORMAT=yyyy-MM-dd HH:mm:ss
      - SPRING_PROFILES_ACTIVE=prod
```

### Kubernetes ConfigMap
```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: app-config
data:
  APP_TIMEZONE: "UTC"
  APP_DATE_FORMAT: "yyyy-MM-dd HH:mm:ss"
```

## Common Timezone Values

- **UTC**: Universal Coordinated Time (recommended for international apps)
- **America/New_York**: Eastern Time
- **Europe/London**: British Time
- **Asia/Dhaka**: Bangladesh Time
- **Asia/Kolkata**: India Time
- **Asia/Tokyo**: Japan Time
- **Australia/Sydney**: Australian Eastern Time

## Date Format Examples

- **ISO 8601**: `yyyy-MM-dd'T'HH:mm:ss'Z'`
- **Simple**: `yyyy-MM-dd HH:mm:ss`
- **US Format**: `MM/dd/yyyy HH:mm:ss`
- **European**: `dd/MM/yyyy HH:mm:ss`
- **Date Only**: `yyyy-MM-dd`
- **12-hour**: `yyyy-MM-dd hh:mm:ss a`

## Testing Different Configurations

```bash
# Test with UTC
curl -X POST http://localhost:9491/graphql \
  -H 'Content-Type: application/json' \
  -d '{"query": "query { getAllEmployees { id createdAt } }"}'

# Expected output with UTC:
# "createdAt": "2025-09-15 06:21:38"

# Test with Asia/Dhaka (using local profile)
java -jar app.jar --spring.profiles.active=local

# Expected output with Asia/Dhaka:
# "createdAt": "15/09/2025 12:21:38"
```

## Migration Guide

If you're migrating from hardcoded timezone:

1. **Remove hardcoded values** from entities
2. **Set environment variables** for your deployment
3. **Choose appropriate profile** for your environment
4. **Test thoroughly** with your expected timezone
5. **Update documentation** for your team

## Best Practices

1. **Use UTC in production** for consistency
2. **Convert to user timezone** in frontend
3. **Use environment variables** for configuration
4. **Test with multiple timezones** during development
5. **Document timezone expectations** for API consumers