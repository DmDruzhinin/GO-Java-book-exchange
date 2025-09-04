package main

import (
	"log"
	"net/http"
	"os"

	"org.bookswap.authgateway/router"
	"org.bookswap.authgateway/storage"
)

func main() {
	if err := storage.ConnectDB(); err != nil {
		log.Fatalf("Failed to connect to DB: %v", err)
	}
	r := router.NewRouter()
	port := os.Getenv("PORT")
	if port == "" {
		port = "8081"
	}
	log.Printf("AuthGateway running on port %s", port)
	http.ListenAndServe(":"+port, r)
}
