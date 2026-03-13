import React, { useState } from 'react';

function App() {
  const API = "http://localhost:8080/api";
  const [result, setResult] = useState("");

  const register = async (u, p, e) => {
    const res = await fetch(`${API}/register?username=${u}&password=${p}&email=${e}`, { method: "POST" });
    const data = await res.json();
    setResult(data.message);
  };

  const login = async (u, p) => {
    const res = await fetch(`${API}/login?username=${u}&password=${p}`, { method: "POST" });
    const data = await res.json();
    setResult(data.userId ? "Login successful! ID: " + data.userId : data.message);
  };

  return (
    <div style={{ padding: "40px", fontFamily: "Arial" }}>
      <h2>Secure Credential Manager</h2>
      <div>
        <h3>Register</h3>
        <input id="ru" placeholder="Username" /> <br />
        <input id="rp" placeholder="Password" /> <br />
        <input id="re" placeholder="Email" /> <br />
        <button onClick={() => register(
          document.getElementById("ru").value,
          document.getElementById("rp").value,
          document.getElementById("re").value
        )}>Register</button>
      </div>

      <div>
        <h3>Login</h3>
        <input id="lu" placeholder="Username" /> <br />
        <input id="lp" placeholder="Password" /> <br />
        <button onClick={() => login(
          document.getElementById("lu").value,
          document.getElementById("lp").value
        )}>Login</button>
      </div>

      <p>{result}</p>
    </div>
  );
}

export default App;
