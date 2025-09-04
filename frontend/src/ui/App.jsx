import React from "react";
import { Routes, Route, Navigate } from "react-router-dom";
import HomeScreen from "./screens/HomeScreen";
import VolumesScreen from "./screens/VolumesScreen";
import OfferVolumeScreen from "./screens/OfferVolumeScreen";
import SwapRequestsScreen from "./screens/SwapRequestsScreen";
import AdminDeskScreen from "./screens/AdminDeskScreen";
import LoginScreen from "./screens/LoginScreen";
import RegisterScreen from "./screens/RegisterScreen";
import Navbar from "./components/Navbar";
import ProtectedRoute from "./components/ProtectedRoute";

export default function App() {
  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/" element={<HomeScreen />} />
        <Route path="/volumes" element={<VolumesScreen />} />
        <Route path="/offer" element={<OfferVolumeScreen />} />
        <Route
          path="/requests"
          element={
            <ProtectedRoute>
              <SwapRequestsScreen />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin"
          element={
            <ProtectedRoute>
              <AdminDeskScreen />
            </ProtectedRoute>
          }
        />
        <Route path="/login" element={<LoginScreen />} />
        <Route path="/register" element={<RegisterScreen />} />
        <Route path="*" element={<Navigate to="/" />} />
      </Routes>
    </>
  );
}
