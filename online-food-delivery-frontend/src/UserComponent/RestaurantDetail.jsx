import React from "react";
import { toast } from "react-toastify"; // Ensure you have toast imported

const RestaurantDetail = () => {
  const user = JSON.parse(sessionStorage.getItem("active-restaurant"));
  const restaurant_jwtToken = sessionStorage.getItem("restaurant-jwtToken");

  const updateRestaurant = (status) => {
    fetch(
      "http://localhost:8080/api/restaurant/update/status?restaurantId=" +
        user.restaurant.id +
        "&status=" +
        status,
      {
        method: "GET",
        headers: {
          Accept: "application/json",
          "Content-Type": "application/json",
          Authorization: "Bearer " + restaurant_jwtToken,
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

            // Update only the restaurant field with the new data from the API response
            user.restaurant = res.restaurants[0];
            // Save the updated object back to sessionStorage
            sessionStorage.setItem("active-restaurant", JSON.stringify(user));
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
            setTimeout(() => {
              window.location.reload(true);
            }, 1000); // Redirect after 1 second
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
        setTimeout(() => {
          window.location.reload(true);
        }, 1000); // Redirect after 1 second
      });
  };

  return (
    <div className="container-fluid mt-5">
      <div className="card shadow-lg p-4">
        <b className="mb-4 text-center">Restaurant Detail</b>
        <div className="row">
          {/* Image on the left side */}
          <div className="col-md-4 d-flex justify-content-center">
            <img
              src={"http://localhost:8080/api/food/" + user.restaurant.image}
              className="img-fluid rounded"
              alt={user.restaurant.name}
              style={{
                maxHeight: "300px",
                objectFit: "cover",
              }}
            />
          </div>

          {/* Details on the right side */}
          <div className="col-md-8">
            <h5 className="text-uppercase fw-bold text-color-second mb-3">
              {user.restaurant.name}
            </h5>
            <div className="row">
              {/* First column of details */}
              <div className="col-md-6">
                <p>
                  <b>Description: </b>
                  {user.restaurant.description}
                </p>
                <p>
                  <b>Location: </b>
                  {user.restaurant.address}
                </p>
                <p>
                  <b>City: </b>
                  {user.restaurant.location.city}
                </p>
                <p>
                  <b>Downtown: </b>
                  {user.restaurant.location.downtown}
                </p>
              </div>

              {/* Second column of details */}
              <div className="col-md-6">
                <p>
                  <b>Manager: </b>
                  {user.restaurant.managerContact}
                </p>
                <p>
                  <b>Email: </b>
                  {user.restaurant.emailId}
                </p>
                <p>
                  <b>Phone: </b>
                  {user.phoneNo}
                </p>
                <p>
                  <b>Latitude: </b>
                  {user.restaurant.latitude}
                </p>
                <p>
                  <b>Longitude: </b>
                  {user.restaurant.longitude}
                </p>
                <p>
                  <b>Status: </b>
                  {user.restaurant.status}
                </p>

                {/* Conditional button for updating status */}
                {user.restaurant.status === "Active" ? (
                  <button
                    className="btn btn-danger"
                    onClick={() => updateRestaurant("Deactivated")}
                  >
                    Deactivate
                  </button>
                ) : (
                  <button
                    className="btn btn-success"
                    onClick={() => updateRestaurant("Active")}
                  >
                    Activate
                  </button>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default RestaurantDetail;
