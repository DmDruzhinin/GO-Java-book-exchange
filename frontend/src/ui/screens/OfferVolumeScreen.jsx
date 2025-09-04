import React, { useState } from "react";
import axios from "axios";
import Container from "@mui/material/Container";
import Typography from "@mui/material/Typography";
import TextField from "@mui/material/TextField";
import Button from "@mui/material/Button";
import Box from "@mui/material/Box";
import { isLoggedIn } from "../../utils/auth";
import { getUserId, getUsername } from "../../utils/user";
import { useNavigate } from "react-router-dom";

export default function OfferVolumeScreen() {
  const [form, setForm] = useState({
    title: "",
    author: "",
    genre: "",
    description: "",
    coverUrl: ""
  });
  const [success, setSuccess] = useState(false);
  const navigate = useNavigate();
  const handleChange = e => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };
  const handleSubmit = async e => {
    e.preventDefault();
    const ownerId = getUserId();
    if (!ownerId) {
      alert("Ошибка: пользователь не найден. Пожалуйста, войдите в систему.");
      return;
    }
    await axios.post("/api/volumes", { ...form, ownerId });
    setSuccess(true);
    setForm({ title: "", author: "", genre: "", description: "", coverUrl: "" });
  };


  if (!isLoggedIn()) {
    return (
      <Container sx={{ mt: 4 }}>
        <Typography variant="h6" color="error" gutterBottom>Только авторизованные пользователи могут предлагать книги для обмена.</Typography>
        <Button variant="contained" color="primary" onClick={() => navigate("/login")}>Войти</Button>
      </Container>
    );
  }

  return (
    <Container sx={{ mt: 4 }}>
      <Typography variant="h5" gutterBottom>Предложить книгу для обмена</Typography>
      <Box component="form" onSubmit={handleSubmit} sx={{ maxWidth: 400 }}>
        <TextField label="Название" name="title" value={form.title} onChange={handleChange} fullWidth margin="normal" required />
        <TextField label="Автор" name="author" value={form.author} onChange={handleChange} fullWidth margin="normal" required />
        <TextField label="Жанр" name="genre" value={form.genre} onChange={handleChange} fullWidth margin="normal" />
        <TextField label="Описание" name="description" value={form.description} onChange={handleChange} fullWidth margin="normal" multiline rows={3} />
        <TextField label="Ссылка на обложку" name="coverUrl" value={form.coverUrl} onChange={handleChange} fullWidth margin="normal" />
        <Button type="submit" variant="contained" color="primary" sx={{ mt: 2 }}>Добавить</Button>
      </Box>
      {success && <Typography color="success.main" sx={{ mt: 2 }}>Книга добавлена!</Typography>}
    </Container>
  );
}
