import { useState } from "react";
import { loginUser } from "../services/api";

function Login({ onLogin }) {

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");

  const login = async () => {

    try {

      const token = await loginUser(
        username,
        password
      );

      localStorage.setItem("token", token);

      onLogin();

    } catch (error) {

      console.error("Login failed:", error);

      alert("Invalid username or password");
    }
  };

  return (
    <div>

      <h2>Login</h2>

      <div>
        <input
          type="text"
          placeholder="Username"
          value={username}
          onChange={event =>
            setUsername(event.target.value)
          }
        />
      </div>

      <div>
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={event =>
            setPassword(event.target.value)
          }
        />
      </div>

      <button onClick={login}>
        Login
      </button>

    </div>
  );
}

export default Login;