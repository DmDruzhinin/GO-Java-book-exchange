import React, { useState } from "react";
import axios from "axios";
import TextField from "@mui/material/TextField";
import Button from "@mui/material/Button";
import Box from "@mui/material/Box";

export default function AddReviewForm({ volumeId, onAdded }) {
  const [form, setForm] = useState({ comment: "", rating: 5 });
  const [success, setSuccess] = useState(false);
  const handleChange = e => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };
  const handleSubmit = async e => {
    e.preventDefault();
    await axios.post("/api/reviews", { ...form, volumeId });
    setSuccess(true);
    setForm({ comment: "", rating: 5 });
    onAdded && onAdded();
  };
  return (
    <Box component="form" onSubmit={handleSubmit} sx={{ mb: 2 }}>
      <TextField label="Комментарий" name="comment" value={form.comment} onChange={handleChange} fullWidth margin="normal" required />
      <TextField label="Оценка" name="rating" type="number" value={form.rating} onChange={handleChange} fullWidth margin="normal" inputProps={{ min: 1, max: 10 }} />
      <Button type="submit" variant="contained" color="primary">Оставить отзыв</Button>
      {success && <span style={{ color: 'green', marginLeft: 8 }}>Спасибо за отзыв!</span>}
    </Box>
  );
}
