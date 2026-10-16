const API_URL = import.meta.env.VITE_API_URL;


const request = async (url, options = {}) => {

  const response = await fetch(url, options);

  // JWT expired or invalid
  if (response.status === 401 || response.status === 403) {

    localStorage.removeItem("token");

    window.dispatchEvent(
      new Event("auth-expired")
    );

    throw new Error("Session expired");
  }

  if (!response.ok) {
    throw new Error(
      `Request failed: ${response.status}`
    );
  }

  return response;
};


export const loginUser = async (
  username,
  password
) => {

  const response = await request(
    `${API_URL}/api/auth/login`,
    {
      method: "POST",

      headers: {
        "Content-Type": "application/json"
      },

      body: JSON.stringify({
        username,
        password
      })
    }
  );

  return response.text();
};


export const getOrders = async (token) => {

  const response = await request(
    `${API_URL}/api/orders`,
    {
      headers: {
        Authorization: `Bearer ${token}`
      }
    }
  );

  return response.json();
};


export const createOrder = async (
  token,
  order
) => {

  const response = await request(
    `${API_URL}/api/orders`,
    {
      method: "POST",

      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`
      },

      body: JSON.stringify(order)
    }
  );

  return response.json();
};


export const updateOrder = async (
  token,
  id,
  order
) => {

  const response = await request(
    `${API_URL}/api/orders/${id}`,
    {
      method: "PUT",

      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`
      },

      body: JSON.stringify(order)
    }
  );

  return response.json();
};


export const deleteOrder = async (
  token,
  id
) => {

  await request(
    `${API_URL}/api/orders/${id}`,
    {
      method: "DELETE",

      headers: {
        Authorization: `Bearer ${token}`
      }
    }
  );
};