import { useState, useEffect } from "react";
import axios from "axios";
import React from "react";
import { useNavigate } from "react-router-dom";

const ViewAllDonations = () => {
  const [foods, setFoods] = useState([]);

  const admin_jwtToken = sessionStorage.getItem("admin-jwtToken");

  let navigate = useNavigate();

  useEffect(() => {
    const getDonatedFoods = async () => {
      const res = await retreiveDonatedFoods();
      if (res) {
        setFoods(res.donationFoods);
      }
    };

    getDonatedFoods();
  }, []);

  const retreiveDonatedFoods = async () => {
    const response = await axios.get(
      "http://localhost:8080/api/restaurant/donation/food/fetch/all",
      {
        headers: {
          Authorization: "Bearer " + admin_jwtToken, // Replace with your actual JWT token
        },
      }
    );
    console.log(response.data);
    return response.data;
  };

  return (
    <div className="mt-3">
      <div
        className="card form-card ms-2 me-2 mb-5 shadow-lg"
        style={{
          height: "45rem",
        }}
      >
        <div
          className="card-header custom-bg-text text-center bg-color"
          style={{
            borderRadius: "1em",
            height: "50px",
          }}
        >
          <h2>Donated Foods</h2>
        </div>
        <div
          className="card-body"
          style={{
            overflowY: "auto",
          }}
        >
          <div className="table-responsive">
            <table className="table table-hover text-color text-center">
              <thead className="table-bordered border-color bg-color custom-bg-text">
                <tr>
                  <th scope="col">Food Name</th>
                  <th scope="col">Description</th>
                  <th scope="col">Category</th>
                  <th scope="col">Quantity</th>
                  <th scope="col">Restaurant</th>
                  <th scope="col">Status</th>
                  <th scope="col">NGO</th>
                </tr>
              </thead>
              <tbody>
                {foods.map((food) => {
                  return (
                    <tr>
                      <td>
                        <b>{food.name}</b>
                      </td>
                      <td>
                        <b>{food.description}</b>
                      </td>
                      <td>
                        <b>{food.category}</b>
                      </td>
                      <td>
                        <b>{food.quantity}</b>
                      </td>
                      <td>
                        <b>{food.restaurant.name}</b>
                      </td>
                      <td>
                        <b>{food.status}</b>
                      </td>
                      <td>
                        <b>{food.ngo ? food.ngo.name : ""}</b>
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
  );
};

export default ViewAllDonations;
