FROM node:24-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:1.30-alpine
RUN apk upgrade --no-cache
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/serviceops/browser /usr/share/nginx/html
LABEL org.opencontainers.image.source="https://github.com/annasz03/felho-devops"
EXPOSE 80
