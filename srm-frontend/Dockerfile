# ============================================
# SRM 前端 Dockerfile
# Vue 3 + Vite + Nginx
# ============================================

FROM nginx:alpine

LABEL maintainer="SRM Team <srm@hjxh.com>"
LABEL description="皇家小虎SRM系统前端"

# 复制构建产物
COPY dist /usr/share/nginx/html

# 复制 nginx 配置
COPY Dockerfile.nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
