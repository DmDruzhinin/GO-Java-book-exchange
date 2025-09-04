FROM golang:1.24-alpine AS builder
WORKDIR /app
COPY . .
RUN go mod download && go build -o auth-gateway-go

FROM alpine:3.19
WORKDIR /app
COPY --from=builder /app/auth-gateway-go .
CMD ["./auth-gateway-go"]
