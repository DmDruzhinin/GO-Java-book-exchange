import React, { useState } from "react";
import axios from "axios";
import Container from "@mui/material/Container";
import Typography from "@mui/material/Typography";
import TextField from "@mui/material/TextField";
import Button from "@mui/material/Button";
import Box from "@mui/material/Box";

export default function LoginScreen() {
  const [form, setForm] = useState({ username: "", password: "" });
  const [error, setError] = useState("");
  const handleChange = e => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };
  const handleSubmit = async e => {
    e.preventDefault();
    setError("");
    try {
      const res = await axios.post("/api/auth/login", form);
      localStorage.setItem("token", res.data.token);
      window.location = "/";
    } catch {
      setError("Неверные данные");
    }
  };
  return (
    <Container sx={{ mt: 4, maxWidth: 400 }}>
      <Typography variant="h5" gutterBottom>Вход</Typography>
      <Box component="form" onSubmit={handleSubmit}>
        <TextField label="Логин" name="username" value={form.username} onChange={handleChange} fullWidth margin="normal" required />
        <TextField label="Пароль" name="password" value={form.password} onChange={handleChange} fullWidth margin="normal" type="password" required />
        <Button type="submit" variant="contained" color="primary" sx={{ mt: 2 }}>Войти</Button>
      </Box>
      {error && <Typography color="error.main" sx={{ mt: 2 }}>{error}</Typography>}
    </Container>
  );
}
