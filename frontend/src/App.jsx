
import { useEffect, useState } from "react";
import Login from "./components/Login";
import Orders from "./components/Orders";
import "./App.css";

function App() {

  const [loggedIn, setLoggedIn] = useState(
    localStorage.getItem("token") !== null
  );


  useEffect(() => {

    const handleAuthExpired = () => {
      setLoggedIn(false);
    };

    window.addEventListener(
      "auth-expired",
      handleAuthExpired
    );

    return () => {
      window.removeEventListener(
        "auth-expired",
        handleAuthExpired
      );
    };

  }, []);


  const handleLogin = () => {
    setLoggedIn(true);
  };


  const logout = () => {

    localStorage.removeItem("token");

    setLoggedIn(false);
  };


  if (!loggedIn) {
    return <Login onLogin={handleLogin} />;
  }


  return (
    <div className="app">

      <div className="header">

        <h1>
          Order Management System
        </h1>

        <button onClick={logout}>
          Logout
        </button>

      </div>

      <Orders />

    </div>
  );
}

export default App;