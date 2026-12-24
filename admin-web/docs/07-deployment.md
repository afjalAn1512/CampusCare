# 07 – Deployment

## Local Development
```bash
cd admin-web
cp .env.example .env
npm install
npm run dev
# http://localhost:5173
```

## Build
```bash
npm run build
# dist/ ফোল্ডার তৈরি হবে
```

## Environment Variables
| Variable | Example | Description |
|----------|---------|-------------|
| `VITE_API_BASE_URL` | `https://api.campuscare.example.com/api` | Backend URL |
| `VITE_APP_NAME` | `CampusCare Admin` | App title |

## Deployment Options

### Vercel (সুপারিশকৃত)
1. GitHub repo connect
2. Root directory: `admin-web`
3. Build command: `npm run build`
4. Output directory: `dist`
5. Env variables যোগ করুন

### Netlify
```toml
# netlify.toml
[build]
  base = "admin-web"
  command = "npm run build"
  publish = "dist"

[[redirects]]
  from = "/*"
  to = "/index.html"
  status = 200
```

### Nginx (VPS)
```nginx
server {
  listen 80;
  server_name admin.campuscare.example.com;
  root /var/www/admin-web/dist;
  index index.html;

  location / {
    try_files $uri $uri/ /index.html;
  }
}
```

## CI/CD (GitHub Actions)
```yaml
name: Deploy Admin Web
on:
  push:
    branches: [main]
    paths: ['admin-web/**']
jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with: { node-version: '18' }
      - run: cd admin-web && npm ci && npm run build
      - name: Deploy to Vercel
        run: npx vercel --prod --token=${{ secrets.VERCEL_TOKEN }}
```

## CORS
Backend-এ `admin-web`-এর origin যোগ করতে হবে:
```java
@CrossOrigin(origins = "https://admin.campuscare.example.com")
```

## Security Checklist
- [ ] HTTPS বাধ্যতামূলক
- [ ] `.env` gitignore-এ
- [ ] Token httpOnly cookie বা নিরাপদ storage
- [ ] Admin role backend-এ যাচাই
- [ ] CSP header সেট