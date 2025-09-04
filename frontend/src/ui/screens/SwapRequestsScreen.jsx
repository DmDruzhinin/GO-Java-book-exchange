import React, { useEffect, useState } from "react";
import axios from "axios";
import Container from "@mui/material/Container";
import Typography from "@mui/material/Typography";
import List from "@mui/material/List";
import ListItem from "@mui/material/ListItem";
import ListItemText from "@mui/material/ListItemText";
import Button from "@mui/material/Button";
import Dialog from "@mui/material/Dialog";
import DialogTitle from "@mui/material/DialogTitle";
import DialogContent from "@mui/material/DialogContent";
import DialogActions from "@mui/material/DialogActions";
import MenuItem from "@mui/material/MenuItem";
import TextField from "@mui/material/TextField";
import Tabs from "@mui/material/Tabs";
import Tab from "@mui/material/Tab";
import Stack from "@mui/material/Stack";
import Avatar from "@mui/material/Avatar";
import SnackbarGlobal from "../widgets/SnackbarGlobal";
import SwapRequestsScreenCreate from "./SwapRequestsScreenCreate";
import { getUserId } from "../../utils/user";

export default function SwapRequestsScreen() {
  const userId = getUserId();
  const [initiated, setInitiated] = useState([]);
  const [owned, setOwned] = useState([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [tab, setTab] = useState(0);
  const [selectedVolume, setSelectedVolume] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });

  useEffect(() => {
    if (!userId) return;
    axios.get(`/api/swaprequests/user/${userId}`).then(res => setInitiated(res.data));
    axios.get(`/api/swaprequests/owner/${userId}`).then(res => setOwned(res.data));
  }, [userId]);

  const fetchRequests = () => {
    if (!userId) return;
    axios.get(`/api/swaprequests/user/${userId}`).then(res => setInitiated(res.data));
    axios.get(`/api/swaprequests/owner/${userId}`).then(res => setOwned(res.data));
  };

  const handleAction = async (id, action) => {
    try {
      await axios.put(`/api/swaprequests/${id}/${action}?ownerId=${userId}`);
      setSnackbar({ open: true, message: action === 'confirm' ? 'Заявка подтверждена!' : 'Заявка отклонена!', severity: 'success' });
      fetchRequests();
    } catch (e) {
      setSnackbar({ open: true, message: e.response?.data?.message || 'Ошибка', severity: 'error' });
    }
  };

  const handleVolumeClick = async (volumeId) => {
    try {
      const res = await axios.get(`/api/volumes/${volumeId}`);
      setSelectedVolume(res.data);
      setModalOpen(true);
    } catch (e) {
      setSelectedVolume(null);
      setModalOpen(false);
    }
  };

  if (!userId) {
    return (
      <Container sx={{ mt: 4 }}>
        <Typography variant="h6" color="error">Только авторизованные пользователи могут просматривать заявки на обмен.</Typography>
        <Button variant="contained" color="primary" href="/login">Войти</Button>
      </Container>
    );
  }

  // Выбор заявок по вкладке
  const tabRequests = tab === 0 ? initiated : owned;
  const filteredRequests = statusFilter === 'ALL'
    ? tabRequests
    : tabRequests.filter(r => r.status === statusFilter);

  const statusColor = s => s === 'APPROVED' ? 'green' : s === 'REJECTED' ? 'red' : '#888';
  const statusIcon = s => (
    <Avatar sx={{ width: 16, height: 16, bgcolor: statusColor(s), mr: 1 }} />
  );

  return (
    <Container sx={{ mt: 4 }}>
      <Typography variant="h5" gutterBottom>Мои заявки на обмен</Typography>
      <SwapRequestsScreenCreate onCreated={fetchRequests} />
      <Tabs value={tab} onChange={(e, v) => setTab(v)} sx={{ mb: 2 }} >
        <Tab label={"Я инициатор"} />
        <Tab label={"Я владелец"} />
      </Tabs>
      <TextField
        select
        label="Статус"
        value={statusFilter}
        onChange={e => setStatusFilter(e.target.value)}
        sx={{ mb: 2, minWidth: 180 }}
      >
        <MenuItem value="ALL">Все</MenuItem>
        <MenuItem value="PENDING">В ожидании</MenuItem>
        <MenuItem value="APPROVED">Подтверждено</MenuItem>
        <MenuItem value="REJECTED">Отклонено</MenuItem>
      </TextField>
      <List>
        {Array.isArray(filteredRequests) && filteredRequests.map(req => {
          const isOwner = req.ownerId === userId;
          const isPending = req.status === 'PENDING';
          return (
            <ListItem key={req.id} divider alignItems="flex-start" secondaryAction={
              isOwner && isPending && tab === 1 && (
                <>
                  <Button onClick={() => handleAction(req.id, 'confirm')} color="success">Подтвердить</Button>
                  <Button onClick={() => handleAction(req.id, 'reject')} color="error" sx={{ml:1}}>Отклонить</Button>
                </>
              )
            }>
              <Stack direction="row" alignItems="center">
                {statusIcon(req.status)}
                <ListItemText
                  primary={
                    <>
                      <b>Заявка #{req.id}</b> — <span style={{color: statusColor(req.status)}}>{req.status}</span>
                      {req.createdAt && (<span style={{marginLeft:8, fontSize:12, color:'#888'}}>от {new Date(req.createdAt).toLocaleString()}</span>)}<br/>
                      <span>Книга: <Button variant="text" onClick={() => handleVolumeClick(req.requestedVolumeId)}>{req.requestedVolumeTitle || '-'}</Button> (владелец: {req.ownerDisplayName || '-'} ID: {req.ownerId || '-'})</span><br/>
                      <span>Книга инициатора: <Button variant="text" onClick={() => handleVolumeClick(req.offeredVolumeId)}>{req.offeredVolumeTitle || '-'}</Button></span><br/>
                      <span>Точка обмена: <b>{req.swapPointName || '-'}</b></span><br/>
                      <span>Инициатор: {req.requesterDisplayName || '-'} (ID: {req.requesterId || '-'})</span>
                    </>
                  }
                />
              </Stack>
            </ListItem>
          );
        })}
      </List>
      <Dialog open={modalOpen} onClose={() => setModalOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Информация о книге</DialogTitle>
        <DialogContent>
          {selectedVolume ? (
            <>
              <Typography variant="h6">{selectedVolume.title}</Typography>
              <Typography>Автор: {selectedVolume.author}</Typography>
              <Typography>Жанр: {selectedVolume.genre}</Typography>
              <Typography>Описание: {selectedVolume.description}</Typography>
              <Typography>Владелец: {selectedVolume.ownerDisplayName}</Typography>
            </>
          ) : (
            <Typography>Не удалось загрузить данные о книге.</Typography>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setModalOpen(false)}>Закрыть</Button>
        </DialogActions>
      </Dialog>
      <SnackbarGlobal {...snackbar} onClose={() => setSnackbar(s => ({ ...s, open: false }))} />
    </Container>
  );
}
