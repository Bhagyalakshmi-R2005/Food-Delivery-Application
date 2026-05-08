import React, { useContext, useState, useEffect } from 'react';
import axios from 'axios';
import { assets } from '../../assets/assets';
const Orders = () => {
  const [data, setData] = useState([]);

  const fetchOrders = async () => {
    try {
      const response = await axios.get("http://localhost:8080/api/orders/all");
      setData(response.data);
    }
    catch (error) {
      console.log("Error while fetching the orders", error);
    }
  };
  const updateStatus = async (event, orderId) => {
    const response = await axios.patch("http://localhost:8080/api/orders/status/" + orderId + "?status=" + event.target.value);

    if (response.status == 200) {
      await fetchOrders();
    }
  };
  useEffect(() => {
    fetchOrders();
  }, []);

  return (
    <div className='container-fluid'>
      <div className="py-5 row">
        <div className="col-12 card p-0 border-0 shadow-sm">
          <div className="table-responsive">
            <table className='table table-hover mb-0'>
              <tbody>
                {data.map((order, index) => {
                  return (
                    <tr key={index}>
                      <td className="text-center align-middle">
                        <img src={assets.parcel} height={48} width={48} />
                      </td>
                      <td className="align-middle">
                        <div className="fw-semibold text-dark">
                          {order.orderedItems.map((item, index) => {
                            if (index === order.orderedItems.length - 1) {
                              return item.name + " x " + item.quantity;
                            }
                            else {
                              return item.name + " x " + item.quantity + ", ";
                            }
                          })}

                        </div>
                        <div className="small text-secondary mt-1">
                          <i className="bi bi-geo-alt-fill me-1"></i>
                          {order.userAddress}
                        </div>
                      </td>
                      <td className="align-middle text-nowrap">
                        ₹{order.amount.toFixed(2)}
                      </td>
                      <td className="align-middle text-nowrap">Items: {order.orderedItems.length}</td>
                      <td className="align-middle">
                        <select className='form-control' style={{ minWidth: "160px" }} onChange={(e) => updateStatus(e, order.id)} value={order.orderStatus}>
                          <option value="Food Preparing">Food Preparing</option>
                          <option value="Out for Delivery">Out for Delivery</option>
                          <option value="Delivered">Delivered</option>
                        </select>
                      </td>

                    </tr>

                  );
                })}


              </tbody>
            </table>
          </div>
        </div>

      </div>
    </div>
  )
}

export default Orders;