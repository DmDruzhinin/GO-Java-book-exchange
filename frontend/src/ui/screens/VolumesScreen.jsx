import React, { useEffect, useState } from "react";
import axios from "axios";
import Container from "@mui/material/Container";
import Typography from "@mui/material/Typography";
import Grid from "@mui/material/Grid";
import VolumeTile from "../widgets/VolumeTile";

export default function VolumesScreen() {
  const [volumes, setVolumes] = useState([]);
  useEffect(() => {
    axios.get("/api/volumes").then(res => setVolumes(res.data));
  }, []);
  console.log('volumes:', volumes);
return (
  <Container sx={{ mt: 4 }}>
    <Typography variant="h5" gutterBottom>Доступные книги для обмена</Typography>
    <Grid container spacing={2}>
      {Array.isArray(volumes) && volumes.map(volume => (
        <Grid item xs={12} sm={6} md={4} key={volume.id}>
          <VolumeTile volume={volume} />
        </Grid>
      ))}
    </Grid>
  </Container>
);
}
