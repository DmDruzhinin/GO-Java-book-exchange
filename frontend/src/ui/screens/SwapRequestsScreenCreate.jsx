import React, { useState, useEffect } from "react";
import axios from "axios";
import Container from "@mui/material/Container";
import Typography from "@mui/material/Typography";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import MenuItem from "@mui/material/MenuItem";
import TextField from "@mui/material/TextField";
import SnackbarGlobal from "../widgets/SnackbarGlobal";
import { getUserId } from "../../utils/user";

export default function SwapRequestsScreenCreate({ onCreated }) {
  const [volumes, setVolumes] = useState([]);
  const [myVolumes, setMyVolumes] = useState([]);
  // Убираем выбор из списка, теперь swapPointName — строка
  // const [swapPoints, setSwapPoints] = useState([]);
  const [form, setForm] = useState({ requestedVolumeId: '', offeredVolumeId: '', swapPointName: '' });
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });
  const userId = getUserId();

  useEffect(() => {
    axios.get("/api/volumes").then(res => setVolumes(res.data));
    axios.get(`/api/volumes/user/${userId}`).then(res => setMyVolumes(res.data));
  }, [userId]);

  const handleChange = e => setForm(f => ({ ...f, [e.target.name]: e.target.value }));

  const handleSubmit = async e => {
    e.preventDefault();
    try {
      await axios.post("/api/swaprequests", { ...form, requesterId: userId }); // обязательно передаем requesterId
      setSnackbar({ open: true, message: "Заявка создана!", severity: "success" });
      setForm({ requestedVolumeId: '', offeredVolumeId: '', swapPointName: '' });
      if (onCreated) onCreated();
    } catch (err) {
      setSnackbar({ open: true, message: err.response?.data?.message || "Ошибка создания заявки", severity: "error" });
    }
  };

  const noBooks = myVolumes.length === 0;
  return (
    <Container sx={{ mt: 2, mb: 2 }}>
      <Typography variant="h6" gutterBottom>Создать заявку на обмен</Typography>
      <Box component="form" onSubmit={handleSubmit} sx={{ maxWidth: 500 }}>
        <TextField
          select
          label="Книга, которую хотите получить"
          name="requestedVolumeId"
          value={form.requestedVolumeId}
          onChange={handleChange}
          fullWidth
          margin="normal"
          required
          disabled={noBooks}
        >
          {volumes.filter(v => v.ownerId !== userId).map(v => (
            <MenuItem key={v.id} value={v.id}>{v.title} (владелец: {v.ownerDisplayName})</MenuItem>
          ))}
        </TextField>
        <TextField
          select
          label="Ваша книга для обмена"
          name="offeredVolumeId"
          value={form.offeredVolumeId}
          onChange={handleChange}
          fullWidth
          margin="normal"
          required
          disabled={noBooks}
        >
          {myVolumes.map(v => (
            <MenuItem key={v.id} value={v.id}>{v.title}</MenuItem>
          ))}
        </TextField>
        <TextField
          label="Точка обмена (введите вручную)"
          name="swapPointName"
          value={form.swapPointName}
          onChange={handleChange}
          fullWidth
          margin="normal"
          required
        />
        <Button type="submit" variant="contained" color="primary" sx={{ mt: 2 }} disabled={noBooks}>Создать заявку</Button>
      </Box>
      {noBooks && <Typography color="warning.main" sx={{ mt: 2 }}>У вас нет книг для обмена. Сначала добавьте свою книгу!</Typography>}
      <SnackbarGlobal {...snackbar} onClose={() => setSnackbar(s => ({ ...s, open: false }))} />
    </Container>
  );
}
