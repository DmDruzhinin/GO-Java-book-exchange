package storage

import (
	"context"
	"errors"
	"os"
	"time"
	"log"

	"org.bookswap.authgateway/model"
	"github.com/jackc/pgx/v5"
)

var db *pgx.Conn

// ConnectDB initializes the global db connection with retry and timeout logic.
func ConnectDB() error {
	var err error
	dsn := os.Getenv("AUTH_DB_DSN")
	for i := 0; i < 5; i++ {
		ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
		db, err = pgx.Connect(ctx, dsn)
		cancel()
		if err == nil {
			return nil
		}
		log.Printf("DB not ready, retrying in 3s: %v", err)
		time.Sleep(3 * time.Second)
	}
	return err
}


func SaveUser(ctx context.Context, user model.User) error {
	var exists int
	err := db.QueryRow(ctx, "SELECT COUNT(*) FROM users WHERE username=$1", user.Username).Scan(&exists)
	if err != nil {
		return err
	}
	if exists > 0 {
		return errors.New("user exists")
	}
	_, err = db.Exec(ctx, "INSERT INTO users (username, email, password_hash) VALUES ($1, $2, $3)", user.Username, user.Email, user.PasswordHash)
	return err
}

func GetUserByUsername(ctx context.Context, username string) (model.User, error) {
	var user model.User
	err := db.QueryRow(ctx, "SELECT id, username, email, password_hash FROM users WHERE username=$1", username).Scan(&user.ID, &user.Username, &user.Email, &user.PasswordHash)
	return user, err
}
