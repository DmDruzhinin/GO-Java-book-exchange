import React from "react";
import Container from "@mui/material/Container";
import Typography from "@mui/material/Typography";

export default function HomeScreen() {
  return (
    <Container sx={{ mt: 5 }}>
      <Typography variant="h4" gutterBottom>
        Добро пожаловать в BookSwap!
      </Typography>
      <Typography variant="body1">
        Здесь вы можете обмениваться книгами, оставлять отзывы, находить новые точки обмена и заводить друзей по интересам.
      </Typography>
      <img src="/books-exchange.png" alt="Обмен книгами" style={{ maxWidth: 600, width: '200%', display: 'block', margin: '0 auto 32px auto', borderRadius: 12 }} />
    </Container>
  );
}
