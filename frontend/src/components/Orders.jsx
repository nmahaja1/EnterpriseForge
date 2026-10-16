import { useEffect, useState } from "react";

import {
  getOrders,
  createOrder as createOrderApi,
  updateOrder as updateOrderApi,
  deleteOrder as deleteOrderApi
} from "../services/api";


function Orders() {

  const [orders, setOrders] = useState([]);

  const [product, setProduct] = useState("");
  const [quantity, setQuantity] = useState("");
  const [price, setPrice] = useState("");

  const [editingOrderId, setEditingOrderId] = useState(null);


  // Load orders when the component starts
  useEffect(() => {

    const token = localStorage.getItem("token");

    getOrders(token)
      .then(data => {
        setOrders(data);
      })
      .catch(error => {
        console.error("Error loading orders:", error);
      });

  }, []);


  // Create a new order
  const createOrder = async () => {

    const token = localStorage.getItem("token");

    try {

      const newOrder = await createOrderApi(
        token,
        {
          product,
          quantity: Number(quantity),
          price: Number(price)
        }
      );

      setOrders([
        ...orders,
        newOrder
      ]);

      clearForm();

    } catch (error) {

      console.error(
        "Error creating order:",
        error
      );
    }
  };


  // Start editing an existing order
  const startEdit = (order) => {

    setEditingOrderId(order.id);

    setProduct(order.product);
    setQuantity(order.quantity);
    setPrice(order.price);
  };


  // Update an existing order
  const updateOrder = async () => {

    const token = localStorage.getItem("token");

    try {

      const updatedOrder =
        await updateOrderApi(
          token,
          editingOrderId,
          {
            product,
            quantity: Number(quantity),
            price: Number(price)
          }
        );

      setOrders(
        orders.map(order =>
          order.id === editingOrderId
            ? updatedOrder
            : order
        )
      );

      clearForm();

    } catch (error) {

      console.error(
        "Error updating order:",
        error
      );
    }
  };


  // Delete an order
  const deleteOrder = async (id) => {

    const token = localStorage.getItem("token");

    try {

      await deleteOrderApi(
        token,
        id
      );

      setOrders(
        orders.filter(
          order => order.id !== id
        )
      );

    } catch (error) {

      console.error(
        "Error deleting order:",
        error
      );
    }
  };


  // Clear the order form
  const clearForm = () => {

    setProduct("");
    setQuantity("");
    setPrice("");
    setEditingOrderId(null);
  };


  return (
    <div>

      <div className="form">

        <h2>Orders</h2>

        <p>
          Number of orders: {orders.length}
        </p>


        <h3>
          {editingOrderId === null
            ? "Create Order"
            : "Edit Order"}
        </h3>


        <input
          type="text"
          placeholder="Product"
          value={product}
          onChange={event =>
            setProduct(event.target.value)
          }
        />


        <input
          type="number"
          placeholder="Quantity"
          value={quantity}
          onChange={event =>
            setQuantity(event.target.value)
          }
        />


        <input
          type="number"
          placeholder="Price"
          value={price}
          onChange={event =>
            setPrice(event.target.value)
          }
        />


        {editingOrderId === null ? (

          <button onClick={createOrder}>
            Create Order
          </button>

        ) : (

          <>
            <button onClick={updateOrder}>
              Update Order
            </button>

            <button onClick={clearForm}>
              Cancel
            </button>
          </>

        )}

      </div>


      <h3>Order List</h3>


      {orders.length === 0 ? (

        <p>No orders found.</p>

      ) : (

        <table className="orders-table">

          <thead>

            <tr>
              <th>ID</th>
              <th>Product</th>
              <th>Quantity</th>
              <th>Price</th>
              <th>Actions</th>
            </tr>

          </thead>


          <tbody>

            {orders.map(order => (

              <tr key={order.id}>

                <td>{order.id}</td>

                <td>
                  {order.product}
                </td>

                <td>
                  {order.quantity}
                </td>

                <td>
                  ${order.price}
                </td>

                <td>

                  <button
                    onClick={() =>
                      startEdit(order)
                    }
                  >
                    Edit
                  </button>


                  <button
                    onClick={() =>
                      deleteOrder(order.id)
                    }
                  >
                    Delete
                  </button>

                </td>

              </tr>

            ))}

          </tbody>

        </table>

      )}

    </div>
  );
}


export default Orders;