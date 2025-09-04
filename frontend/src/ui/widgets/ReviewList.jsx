import React, { useEffect, useState } from "react";
import axios from "axios";
import Typography from "@mui/material/Typography";
import List from "@mui/material/List";
import ListItem from "@mui/material/ListItem";
import ListItemText from "@mui/material/ListItemText";

export default function ReviewList({ volumeId }) {
  const [reviews, setReviews] = useState([]);
  useEffect(() => {
    axios.get(`/api/reviews/volume/${volumeId}`).then(res => setReviews(res.data));
  }, [volumeId]);
  if (!Array.isArray(reviews)) {
  console.log('reviews is not array:', reviews);
  return <Typography variant="body2">Нет отзывов</Typography>;
}
return (
  <List dense>
    {reviews.map(r => (
      <ListItem key={r.id} divider>
        <ListItemText
          primary={r.comment}
          secondary={`Оценка: ${r.rating} — ${r.reviewerName || "Аноним"}`}
        />
      </ListItem>
    ))}
  </List>
);
}
