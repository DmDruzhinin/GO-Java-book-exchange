import React from "react";
import { Link, useNavigate } from "react-router-dom";
import AppBar from "@mui/material/AppBar";
import Toolbar from "@mui/material/Toolbar";
import Typography from "@mui/material/Typography";
import Button from "@mui/material/Button";
import { isLoggedIn, removeToken, getToken } from "../../utils/auth";

function getUsernameFromToken() {
  try {
    const token = getToken();
    if (!token) return null;
    const payload = JSON.parse(atob(token.split(".")[1]));
    return payload.username;
  } catch {
    return null;
  }
}

export default function Navbar() {
  const navigate = useNavigate();
  const logged = isLoggedIn();
  const username = getUsernameFromToken();
  const handleLogout = () => {
    removeToken();
    navigate("/login");
  };
  return (
    <AppBar position="static" color="primary">
      <Toolbar>
        <Typography variant="h6" sx={{ flexGrow: 1 }}>
          BookSwap
        </Typography>
        <Button color="inherit" component={Link} to="/">Главная</Button>
        <Button color="inherit" component={Link} to="/volumes">Книги</Button>
        <Button color="inherit" component={Link} to="/offer">Предложить</Button>
        <Button color="inherit" component={Link} to="/requests">Мои заявки</Button>
        <Button color="inherit" component={Link} to="/admin">Админ</Button>
        {!logged && <Button color="inherit" component={Link} to="/login">Войти</Button>}
        {!logged && <Button color="inherit" component={Link} to="/register">Регистрация</Button>}
        {logged && <Typography sx={{ mx: 2 }}>{username}</Typography>}
        {logged && <Button color="inherit" onClick={handleLogout}>Выйти</Button>}
      </Toolbar>
    </AppBar>
  );
}
