FROM node:22.6.0-alpine AS build

ARG NPM_COMMAND=build:docker

WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund

COPY . .
RUN npm run ${NPM_COMMAND}

FROM nginx:1.27.1-alpine AS release

ENV TZ=Europe/Moscow

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html/

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]