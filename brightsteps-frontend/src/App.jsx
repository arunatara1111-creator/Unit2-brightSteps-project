import React from "react";
import {
  BrowserRouter,
  Routes,
  Route
} from "react-router";
import Header from "./layout/Header";
import Navbar from "./layout/Navbar";
import Footer from "./layout/Footer";
import Home from "./pages/Home"
import About from "./pages/About"
import ChildView from "./pages/childProfile/ChildView";
import ParentView from "./pages/parentProfile/ParentView";
import Login from "./pages/Login";

import ProtectedRoute from "./components/ProtectedRoute";

function App() {
  document.title = "Bright Steps";
  
  
  return (
      
   <BrowserRouter>

    <Header />

    <Navbar />

    <Routes>

    <Route
        path="/"
        element={<Home />}
      />

    <Route
        path="/about"
        element={<About />}
      />
      
      <Route
          path="/login"
          element={<Login />}
     />
      <Route
        path="/child-profile"
        element={
          <ProtectedRoute allowedRole="CHILD">
            <ChildView />
          </ProtectedRoute>
        }
      />

      <Route
        path="/parent-profile"
        element={
          <ProtectedRoute allowedRole="PARENT">
              <ParentView />
          </ProtectedRoute>
      }
      />



    </Routes>

    <Footer />

    </BrowserRouter>
    
    
  );
}

export default App;