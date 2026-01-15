import { Link, NavLink } from "react-router-dom";
import {useAuth} from "./AuthProvider";
import NotificationsDropdown from "./NotificationsDropdown";
import { useState } from "react";

export default function Navbar() {
    const {isAuthenticated, user, logout} = useAuth()
    const [notifOpen, setNotifOpen] = useState(false)

  return (
    <nav className="bg-brand-secondary text-white px-6 py-3 flex justify-between items-center shadow-md">
      {/* Logo */}
      <Link to="/" className="text-xl font-bold text-white hover:text-brand-light transition-colors">
        VisualRent
      </Link>

      {/* Navigation Links */}
      <div className="space-x-4 flex items-center">
        <NavLink
          to="/"
          className={({ isActive }) =>
            isActive ? "text-brand-primary" : "hover:text-brand-primary/80 transition-colors"
          }
        >
          Home
        </NavLink>

        <NavLink
          to="/products"
          className={({ isActive }) =>
            isActive ? "text-brand-primary" : "hover:text-brand-primary/80 transition-colors"
          }
        >
          Catàleg
        </NavLink>

        <NavLink
          to="/about"
          className={({ isActive }) =>
            isActive ? "text-brand-primary" : "hover:text-brand-primary/80 transition-colors"
          }
        >
          Qui Som
        </NavLink>

        {isAuthenticated ? (
          <>
            {user?.role === "USER" && (
              <NavLink
                to="/sessions"
                className={({ isActive }) =>
                  isActive ? "text-brand-primary" : "hover:text-brand-primary/80 transition-colors"
                }
              >
                Sessions
              </NavLink>
            )}

            {user?.role === "ADMIN" && (
              <>
                <NavLink
                  to="/admin/products/new"
                  className={({ isActive }) =>
                    isActive ? "text-brand-primary" : "hover:text-brand-primary/80 transition-colors"
                  }
                >
                  Alta Producte
                </NavLink>
                <NavLink
                  to="/admin/revisio"
                  className={({ isActive }) =>
                    isActive ? "text-brand-primary" : "hover:text-brand-primary/80 transition-colors"
                  }
                >
                  Revisio de Continguts
                </NavLink>
              </>
            )}

            <NavLink
              to="/profile/edit"
              aria-label="editar-perfil"
              className={({ isActive }) =>
                isActive ? "text-brand-primary" : "hover:text-brand-primary/80 transition-colors"
              }
            >
              Editar perfil
            </NavLink>

              {/* Notification bell */}
              <div className="relative inline-block align-middle">
                  <button aria-label="Notificacions" className="mr-3" onClick={() => setNotifOpen(o => !o)}>
                      <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6 6 0 10-12 0v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
                      </svg>
                  </button>
                  {/* Notifications dropdown */}
                  {notifOpen && isAuthenticated && user?.id && (
                      <div className="absolute right-0 mt-2 w-80 bg-white text-black rounded shadow-lg z-50">
                          <NotificationsDropdown userId={user.id} onClose={() => setNotifOpen(false)} />
                      </div>
                  )}
              </div>

              <button
                  onClick={() => { logout(); }}
                  className="hover:text-brand-primary/80 transition-colors"
              >
                  Tancar sessió
              </button>
          </>
        ) : (
          <NavLink
            to="/login"
            className={({ isActive }) =>
              isActive ? "text-brand-primary" : "hover:text-brand-primary/80 transition-colors"
            }
          >
            Iniciar sessió
          </NavLink>
        )}

      </div>
    </nav>
  );
}