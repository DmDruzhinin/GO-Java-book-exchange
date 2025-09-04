package model

import (
	"testing"
	"github.com/stretchr/testify/assert"
)

func TestUserStruct(t *testing.T) {
	u := User{ID: 1, Username: "test", Email: "t@t.ru", PasswordHash: "hash"}
	assert.Equal(t, int64(1), u.ID)
	assert.Equal(t, "test", u.Username)
	assert.Equal(t, "t@t.ru", u.Email)
	assert.Equal(t, "hash", u.PasswordHash)
}
