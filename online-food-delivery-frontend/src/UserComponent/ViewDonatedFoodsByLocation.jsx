import { useState, useEffect } from "react";
import axios from "axios";
import React from "react";
import { useNavigate } from "react-router-dom";
import { toast, ToastContainer } from "react-toastify";

const ViewDonatedFoodsByLocation = () => {
  const [foods, setFoods] = useState([]);

  const ngo = JSON.parse(sessionStorage.getItem("active-ngo"));
  const ngo_jwtToken = sessionStorage.getItem("ngo-jwtToken");
  let navigate = useNavigate();

  useEffect(() => {
    if (ngo && ngo.status === "Active" && ngo.ngo) {
      retrieveDonatedFoodsByLocation(ngo.ngo.location.id);
    }
  }, []);

  const retrieveDonatedFoodsByLocation = async (locationId) => {
    try {
      const response = await axios.get(
        `http://localhost:8080/api/restaurant/donation/food/fetch/location-wise?locationId=${locationId}`,
        {
          headers: {
            Authorization: `Bearer ${ngo_jwtToken}`,
          },
        }
      );
      setFoods(response.data.donationFoods || []);
    } catch (error) {
      console.error(error);
      toast.error("Error fetching donated foods", {
        position: "top-center",
        autoClose: 1000,
      });
    }
  };

  const updateRestaurant = (donationFoodId) => {
    fetch(
      `http://localhost:8080/api/restaurant/donation/food/update/status?donationFoodId=${donationFoodId}&ngoId=${ngo.ngo.id}`,
      {
        method: "GET",
        headers: {
          Accept: "application/json",
          "Content-Type": "application/json",
          Authorization: "Bearer " + ngo_jwtToken,
        },
      }
    )
      .then((result) => {
        result.json().then((res) => {
          if (res.success) {
            toast.success(res.responseMessage, {
              position: "top-center",
              autoClose: 1000,
              hideProgressBar: false,
              closeOnClick: true,
              pauseOnHover: true,
              draggable: true,
              progress: undefined,
            });

            setTimeout(() => {
              window.location.reload(true);
            }, 2000); // Redirect after 3 seconds
          } else if (!res.success) {
            toast.error(res.responseMessage, {
              position: "top-center",
              autoClose: 1000,
              hideProgressBar: false,
              closeOnClick: true,
              pauseOnHover: true,
              draggable: true,
              progress: undefined,
            });
            // setTimeout(() => {
            //   window.location.reload(true);
            // }, 1000); // Redirect after 3 seconds
          }
        });
      })
      .catch((error) => {
        console.error(error);
        toast.error("It seems server is down", {
          position: "top-center",
          autoClose: 1000,
          hideProgressBar: false,
          closeOnClick: true,
          pauseOnHover: true,
          draggable: true,
          progress: undefined,
        });
        // setTimeout(() => {
        //   window.location.reload(true);
        // }, 1000); // Redirect after 3 seconds
      });
  };

  return (
    <div className="mt-3">
      <div
        className="card form-card ms-2 me-2 mb-5 shadow-lg"
        style={{ height: "45rem" }}
      >
        <div
          className="card-header custom-bg-text text-center bg-color"
          style={{ borderRadius: "1em", height: "50px" }}
        >
          <h2>Donated Food</h2>
        </div>
        <div className="card-body" style={{ overflowY: "auto" }}>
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
                  <th scope="col">Action</th>
                </tr>
              </thead>
              <tbody>
                {foods.map((food) => (
                  <tr key={food.id}>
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
                      <button
                        onClick={() => updateRestaurant(food.id)}
                        className="btn btn-sm bg-dark text-white ms-2"
                      >
                        Collect
                      </button>
                      <ToastContainer />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ViewDonatedFoodsByLocation;
