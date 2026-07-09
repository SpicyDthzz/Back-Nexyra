# Backend - SpicyTechzz

## Ejecutar localmente

```bash
cd backend
cp .env.example .env
./mvnw spring-boot:run
```

## Variables de entorno

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `MAIL_HOST`
- `MAIL_PORT`
- `MAIL_USERNAME`
- `MAIL_PASSWORD`
- `MAIL_FROM`
- `GOOGLE_CLIENT_ID`
- `CLOUDINARY_CLOUD_NAME`
- `CLOUDINARY_API_KEY`
- `CLOUDINARY_API_SECRET`

## Verificar build

```bash
./mvnw -q -DskipTests compile
```
