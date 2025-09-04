import React, { useState } from "react";
import axios from "axios";
import Container from "@mui/material/Container";
import Typography from "@mui/material/Typography";
import TextField from "@mui/material/TextField";
import Button from "@mui/material/Button";
import Box from "@mui/material/Box";

export default function RegisterScreen() {
  const [form, setForm] = useState({ username: "", password: "", email: "" });
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState("");
  const handleChange = e => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };
  const handleSubmit = async e => {
    e.preventDefault();
    setError("");
    try {
      await axios.post("/api/auth/register", form);
      setSuccess(true);
      setForm({ username: "", password: "", email: "" });
    } catch {
      setError("Ошибка регистрации");
    }
  };
  return (
    <Container sx={{ mt: 4, maxWidth: 400 }}>
      <Typography variant="h5" gutterBottom>Регистрация</Typography>
      <Box component="form" onSubmit={handleSubmit}>
        <TextField label="Логин" name="username" value={form.username} onChange={handleChange} fullWidth margin="normal" required />
        <TextField label="Email" name="email" value={form.email} onChange={handleChange} fullWidth margin="normal" />
        <TextField label="Пароль" name="password" value={form.password} onChange={handleChange} fullWidth margin="normal" type="password" required />
        <Button type="submit" variant="contained" color="primary" sx={{ mt: 2 }}>Зарегистрироваться</Button>
      </Box>
      {success && <Typography color="success.main" sx={{ mt: 2 }}>Успешно! Теперь войдите.</Typography>}
      {error && <Typography color="error.main" sx={{ mt: 2 }}>{error}</Typography>}
    </Container>
  );
}
