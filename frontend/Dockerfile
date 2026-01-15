ARG NODE_ALPINE_VERSION=23.3.0-alpine
ARG NGINX_ALPINE_VERSION=1.27.2-alpine

FROM node:${NODE_ALPINE_VERSION} AS build

WORKDIR /usr/src/app

COPY package*.json ./
RUN npm install

COPY . .
RUN npm run build


FROM nginx:${NGINX_ALPINE_VERSION} AS production

WORKDIR /usr/share/nginx/html

COPY --from=build /usr/src/app/build /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

ENTRYPOINT ["nginx", "-g", "daemon off;"]