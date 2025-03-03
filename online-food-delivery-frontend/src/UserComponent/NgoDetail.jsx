import React from "react";
import { toast } from "react-toastify"; // Ensure you have toast imported

const NgoDetail = () => {
  const user = JSON.parse(sessionStorage.getItem("active-ngo"));
  const ngo_jwtToken = sessionStorage.getItem("ngo-jwtToken");

  const updateNgo = (status) => {
    fetch(
      "http://localhost:8080/api/ngo/update/status?ngoId=" +
        user.ngo.id +
        "&status=" +
        status,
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

            // Update only the ngo field with the new data from the API response
            user.ngo = res.ngos[0];
            // Save the updated object back to sessionStorage
            sessionStorage.setItem("active-ngo", JSON.stringify(user));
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
        <b className="mb-4 text-center">NGO Detail</b>
        <div className="row">
          {/* Image on the left side */}
          <div className="col-md-4 d-flex justify-content-center">
            <img
              src={"http://localhost:8080/api/food/" + user.ngo.image}
              className="img-fluid rounded"
              alt={user.ngo.name}
              style={{
                maxHeight: "300px",
                objectFit: "cover",
              }}
            />
          </div>

          {/* Details on the right side */}
          <div className="col-md-8">
            <h5 className="text-uppercase fw-bold text-color-second mb-3">
              {user.ngo.name}
            </h5>
            <div className="row">
              {/* First column of details */}
              <div className="col-md-6">
                <p>
                  <b>Description: </b>
                  {user.ngo.description}
                </p>
                <p>
                  <b>Location: </b>
                  {user.ngo.address}
                </p>
                <p>
                  <b>City: </b>
                  {user.ngo.location.city}
                </p>
                <p>
                  <b>Downtown: </b>
                  {user.ngo.location.downtown}
                </p>
              </div>

              {/* Second column of details */}
              <div className="col-md-6">
                <p>
                  <b>Manager: </b>
                  {user.ngo.ngoContact}
                </p>
                <p>
                  <b>Email: </b>
                  {user.ngo.emailId}
                </p>
                <p>
                  <b>Phone: </b>
                  {user.phoneNo}
                </p>
                <p>
                  <b>Latitude: </b>
                  {user.ngo.latitude}
                </p>
                <p>
                  <b>Longitude: </b>
                  {user.ngo.longitude}
                </p>
                <p>
                  <b>Status: </b>
                  {user.ngo.status}
                </p>

                {/* Conditional button for updating status */}
                {/* {user.ngo.status === "Active" ? (
                  <button
                    className="btn btn-danger"
                    onClick={() => updateNgo("Deactivated")}
                  >
                    Deactivate
                  </button>
                ) : (
                  <button
                    className="btn btn-success"
                    onClick={() => updateNgo("Active")}
                  >
                    Activate
                  </button>
                )} */}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default NgoDetail;
