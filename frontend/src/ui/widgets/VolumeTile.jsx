import React, { useState, useEffect } from "react";
import Card from "@mui/material/Card";
import CardContent from "@mui/material/CardContent";
import CardMedia from "@mui/material/CardMedia";
import Typography from "@mui/material/Typography";
import ReviewList from "./ReviewList";
import AddReviewForm from "./AddReviewForm";
import Button from "@mui/material/Button";
import SnackbarGlobal from "./SnackbarGlobal";
import { isLoggedIn } from "../../utils/auth";
import { getUserId } from "../../utils/user";
import api from "../../utils/axios";

export default function VolumeTile({ volume }) {
  const [refresh, setRefresh] = useState(false);
  const [swapRequested, setSwapRequested] = useState(false);
  const logged = isLoggedIn();
  const userId = getUserId();
  const isOwner = userId && Number(volume.ownerId) === Number(userId);

  useEffect(() => {
    async function checkSwapRequest() {
      // Проверяем только если пользователь залогинен и не владелец
      if (!logged || isOwner) return;
      try {
        // Получаем все заявки пользователя
        const res = await api.get(`/api/swaprequests/user/${userId}`);
        // Проверяем, есть ли активная заявка на этот volume
        const found = Array.isArray(res.data) && res.data.some(r => r.requestedVolumeId === volume.id && r.status === 'PENDING');
        setSwapRequested(found);
      } catch (e) {
        // Не показываем ошибку пользователю
      }
    }
    checkSwapRequest();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [volume.id, userId, logged, isOwner]);
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });

  const handleOffer = async () => {
    if (!userId || !volume.id) {
      console.error('userId or volume.id is missing:', { userId, volumeId: volume.id });
      setSnackbar({ open: true, message: 'Ошибка: не удалось определить пользователя или книгу.', severity: 'error' });
      return;
    }
    try {
      console.log('Creating swap request:', { requestedVolumeId: volume.id, requesterId: userId });
      await api.post("/api/swaprequests", { requestedVolumeId: volume.id, requesterId: userId });
      setSwapRequested(true);
      setSnackbar({ open: true, message: "Заявка на обмен отправлена!", severity: "success" });
    } catch (e) {
      setSnackbar({ open: true, message: e.response?.data?.message || (e.response?.data ? JSON.stringify(e.response.data) : "Ошибка при отправке заявки на обмен"), severity: "error" });
    }
  };


  return (
    <Card sx={{ minHeight: 400, maxWidth: 320, width: '100%', display: "flex", flexDirection: "column", justifyContent: 'space-between' }}>
      {volume.coverUrl && (
        <CardMedia
          component="img"
          height="140"
          image={volume.coverUrl}
          alt={volume.title}
        />
      )}
      <CardContent sx={{ flexGrow: 1, display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
        <Typography variant="h6" noWrap>{volume.title}</Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
          Автор: {volume.author || "Неизвестно"}
        </Typography>
        <Typography variant="body2" sx={{ mt: 1 }}>{volume.description}</Typography>
        <Typography variant="body2" color="secondary" sx={{ mb: 1 }}>
          Владелец: {volume.ownerDisplayName || volume.ownerId || 'Неизвестно'}
        </Typography>
        {volume.holderDisplayName && (
          <Typography variant="body2" color="warning.main" sx={{ mb: 1 }}>
            Сейчас у: {volume.holderDisplayName}
          </Typography>
        )}
        {/* Кнопка "Вернуть книгу" для арендатора */}
        {logged && volume.holderId && Number(volume.holderId) === Number(userId) && (
          <Button variant="contained" color="warning" sx={{ mt: 1, mb: 1 }} onClick={async () => {
            try {
              await api.patch(`/api/volumes/${volume.id}/return`, {}, { headers: { 'X-User-Id': userId } });
              setSnackbar({ open: true, message: 'Книга возвращена владельцу!', severity: 'success' });
              setRefresh(r => !r);
              setSwapRequested(false); // сбрасываем заявку, если книга возвращена
            } catch (e) {
              setSnackbar({ open: true, message: 'Ошибка при возврате книги', severity: 'error' });
            }
          }}>
            Вернуть книгу
          </Button>
        )}
        {/* Кнопка "Предложить обмен" только если не владелец, не holder и нет заявки */}
        {logged && !isOwner && !swapRequested && (!volume.holderId || Number(volume.holderId) !== Number(userId)) && (
          <Button variant="contained" color="success" sx={{ mt: 1, mb: 1 }} onClick={handleOffer}>
            Предложить обмен
          </Button>
        )}
        {/* Не показывать кнопку "Заявка отправлена", если книга уже у пользователя */}
        {logged && !isOwner && swapRequested && (!volume.holderId || Number(volume.holderId) !== Number(userId)) && (
          <Button variant="contained" color="success" sx={{ mt: 1, mb: 1 }} disabled>
            Заявка отправлена
          </Button>
        )}
        {isOwner && (
          <>
            <Typography variant="caption" color="warning.main" sx={{ mt: 1, mb: 1 }}>
              Это ваша книга
            </Typography>
            <Typography variant="subtitle2" color="primary" sx={{ mt: 2, mb: 1 }}>
              Отзывы о вашей книге
            </Typography>
            <ReviewList volumeId={volume.id} key={refresh}/>
          </>
        )}
        {!isOwner && <AddReviewForm volumeId={volume.id} onAdded={() => setRefresh(r => !r)} />} 
      </CardContent>
      <SnackbarGlobal {...snackbar} onClose={() => setSnackbar(s => ({ ...s, open: false }))} />
    </Card>
  );
}
