import { BrowserRouter, Routes, Route } from "react-router-dom";
import Navbar from "../components/Navbar";
import Footer from "../components/Footer";
import Home from "../pages/Home";
import About from "../pages/About";
import NewProduct from "../pages/NewProduct";
import Login from "../pages/Login";
import {AuthRequirement} from "../components/AuthRequirement";
import ViewProduct from "../pages/ViewProduct";
import SignUp from "../pages/SignUp";
import Catalog from "../pages/Catalog";
import {ToastContainer} from "../components/Toast";
import EditProduct from "../pages/EditProduct";
import EditProfile from "../pages/EditProfile";
import SessionsPage from "../pages/SessionsPage";
import ContentReview from "../pages/ContentReview";


export default function AppRoutes() {
  return (
    <BrowserRouter>
      <div className="flex flex-col min-h-screen">
        <Navbar />
        <main className="flex-1 flex flex-col">
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/about" element={<About />} />
              <Route path="/products" element={<Catalog />} />
              <Route element={<AuthRequirement loggedIn={false} />}>
                <Route path="/login" element={<Login />} />
                <Route path="/signup" element={<SignUp />} />
            </Route>
            <Route element={<AuthRequirement loggedIn={true} requiredRole={"USER"} />}>
              <Route path="/sessions" element={<SessionsPage />} />
            </Route>
            <Route element={<AuthRequirement loggedIn={true} />}>
                <Route path="/profile/edit" element={<EditProfile />} />
            </Route>
            <Route element={<AuthRequirement loggedIn={true} requiredRole={"ADMIN"} />}>
              <Route path="/admin/products/new" element={<NewProduct />} />
              <Route path="/admin/products/:productId/edit" element={<EditProduct />} />
              <Route path="/admin/revisio" element={<ContentReview />} />
              <Route path="/admin/products/:productId/view" element={<ViewProduct />} />
            </Route>
          </Routes>
        </main>
        <Footer />
        <ToastContainer />
      </div>
    </BrowserRouter>
  );
}