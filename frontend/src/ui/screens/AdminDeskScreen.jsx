import React, { useEffect, useState } from "react";
import axios from "axios";
import Container from "@mui/material/Container";
import Typography from "@mui/material/Typography";
import Table from "@mui/material/Table";
import TableBody from "@mui/material/TableBody";
import TableCell from "@mui/material/TableCell";
import TableContainer from "@mui/material/TableContainer";
import TableHead from "@mui/material/TableHead";
import TableRow from "@mui/material/TableRow";
import Paper from "@mui/material/Paper";
import Button from "@mui/material/Button";


export default function AdminDeskScreen() {
  const [code, setCode] = useState("");
  const [access, setAccess] = useState(false);
  const [swaps, setSwaps] = useState([]);
  const [volumes, setVolumes] = useState([]);
  const [users, setUsers] = useState([]);

  useEffect(() => {
    if (access) {
      axios.get("/api/admin/swaps").then(res => setSwaps(Array.isArray(res.data) ? res.data : []));
      axios.get("/api/admin/volumes").then(res => setVolumes(Array.isArray(res.data) ? res.data : []));
      axios.get("/api/admin/users").then(res => setUsers(Array.isArray(res.data) ? res.data : []));
    }
  }, [access]);

  if (!access) {
    return (
      <Container sx={{ mt: 8, maxWidth: 400 }}>
        <Typography variant="h5" gutterBottom>Доступ к админ-панели</Typography>
        <form onSubmit={e => { e.preventDefault(); if (code === "admin") setAccess(true); else setCode(""); }}>
          <input
            type="password"
            value={code}
            onChange={e => setCode(e.target.value)}
            placeholder="Введите код доступа"
            style={{ width: '100%', padding: 12, fontSize: 18, marginBottom: 16, borderRadius: 6, border: '1px solid #aaa' }}
            autoFocus
          />
          <Button type="submit" variant="contained" color="primary" fullWidth>Войти</Button>
        </form>
      </Container>
    );
  }

  const handleApprove = id => {
    axios.post(`/api/admin/swaps/${id}/approve`).then(() => {
      setSwaps(swaps => swaps.map(s => s.id === id ? { ...s, status: "APPROVED" } : s));
    });
  };

  const handleReject = id => {
    axios.post(`/api/admin/swaps/${id}/reject`).then(() => {
      setSwaps(swaps => swaps.map(s => s.id === id ? { ...s, status: "REJECTED" } : s));
    });
  };

  const handleDeleteVolume = async (id) => {
    await axios.delete(`/api/admin/volumes/${id}`);
    setVolumes(volumes => volumes.filter(v => v.id !== id));
  };

  const handleDeleteUser = async (id) => {
    await axios.delete(`/api/admin/users/${id}`);
    setUsers(users => users.filter(u => u.id !== id));
  };

  console.log('swaps:', swaps);

  return (
    <Container sx={{ mt: 4 }}>
      <Typography variant="h5" gutterBottom>Пользователи</Typography>
      <TableContainer component={Paper} sx={{ mb: 4 }}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>ID</TableCell>
              <TableCell>Логин</TableCell>
              <TableCell>Email</TableCell>
              <TableCell>Имя</TableCell>
              <TableCell>Действия</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {users.map(user => (
              <TableRow key={user.id}>
                <TableCell>{user.id}</TableCell>
                <TableCell>{user.username}</TableCell>
                <TableCell>{user.email}</TableCell>
                <TableCell>{user.displayName}</TableCell>
                <TableCell>
                  <Button size="small" color="error" onClick={() => handleDeleteUser(user.id)}>Удалить</Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Typography variant="h5" gutterBottom>Книги</Typography>
      <TableContainer component={Paper} sx={{ mb: 4 }}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>ID</TableCell>
              <TableCell>Название</TableCell>
              <TableCell>Автор</TableCell>
              <TableCell>Жанр</TableCell>
              <TableCell>Владелец</TableCell>
              <TableCell>Действия</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {volumes.map(volume => (
              <TableRow key={volume.id}>
                <TableCell>{volume.id}</TableCell>
                <TableCell>{volume.title}</TableCell>
                <TableCell>{volume.author}</TableCell>
                <TableCell>{volume.genre}</TableCell>
                <TableCell>{volume.ownerDisplayName || volume.ownerId || '-'}</TableCell>
                <TableCell>
                  <Button size="small" color="error" onClick={() => handleDeleteVolume(volume.id)}>Удалить</Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Typography variant="h5" gutterBottom>Админ-панель: заявки на обмен</Typography>
      <TableContainer component={Paper} sx={{ mt: 2 }}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>ID</TableCell>
              <TableCell>Статус</TableCell>
              <TableCell>Желаемая книга</TableCell>
              <TableCell>Книга, предлагаемая в обмен</TableCell>
              <TableCell>Владелец книги</TableCell>
              <TableCell>Арендатор (заявитель)</TableCell>
              <TableCell>Точка обмена</TableCell>
              <TableCell>Действия</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {Array.isArray(swaps) && swaps.map(row => (
              <TableRow key={row.id}>
                <TableCell>{row.id}</TableCell>
                <TableCell>{row.status}</TableCell>
                <TableCell>{row.requestedVolumeTitle || row.requestedVolumeId}</TableCell>
                <TableCell>{row.offeredVolumeTitle || row.offeredVolumeId || '-'}</TableCell>
                <TableCell>{row.ownerDisplayName || row.ownerId}</TableCell>
                <TableCell>{row.requesterDisplayName || row.requesterId}</TableCell>
                <TableCell>{row.swapPointName || row.swapPointId || '-'}</TableCell>
                <TableCell>
                  <Button size="small" color="success" onClick={() => handleApprove(row.id)} disabled={row.status !== "PENDING"}>Одобрить</Button>
                  <Button size="small" color="error" onClick={() => handleReject(row.id)} disabled={row.status !== "PENDING"}>Отклонить</Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
    </Container>
  );
}
