import { useState, useEffect } from "react";
import axios from "axios";
import { ToastContainer, toast } from "react-toastify";
import { useNavigate } from "react-router-dom";
import { GoogleMap, Marker, useJsApiLoader } from "@react-google-maps/api";

const AddRestaurantForm = () => {
  const [locations, setLocations] = useState([]);
  const [latitude, setLatitude] = useState("");
  const [longitude, setLongitude] = useState("");
  const [selectedImage, setSelectImage] = useState(null);

  const restaurantManager = JSON.parse(
    sessionStorage.getItem("active-restaurant")
  );

  const restaurant_manager = JSON.parse(
    sessionStorage.getItem("active-restaurant")
  );
  const restaurant_jwtToken = sessionStorage.getItem("restaurant-jwtToken");

  let navigate = useNavigate();

  const retrieveAllLocations = async () => {
    const response = await axios.get(
      "http://localhost:8080/api/location/fetch/all"
    );
    return response.data;
  };

  useEffect(() => {
    const getAllLocations = async () => {
      const res = await retrieveAllLocations();
      if (res) {
        setLocations(res.locations);
      }
    };
    getAllLocations();
  }, []);

  const [restaurant, setRestaurant] = useState({
    name: "",
    address: "",
    locationId: "",
    managerContact: "",
    emailId: "",
    managerId: "",
    description: "",
  });

  const handleInput = (e) => {
    setRestaurant({ ...restaurant, [e.target.name]: e.target.value });
  };

  const saveRestaurant = (e) => {
    e.preventDefault();
    if (
      !restaurant.name ||
      !restaurant.address ||
      !restaurant.locationId ||
      !latitude ||
      !longitude
    ) {
      toast.error("Missing Input!!!", {
        position: "top-center",
        autoClose: 3000,
      });
      return;
    }

    const formData = new FormData();
    formData.append("image", selectedImage);
    formData.append("name", restaurant.name);
    formData.append("address", restaurant.address);
    formData.append("locationId", restaurant.locationId);
    formData.append("managerContact", restaurant.managerContact);
    formData.append("emailId", restaurant.emailId);
    formData.append("latitude", latitude);
    formData.append("longitude", longitude);
    formData.append("managerId", restaurant_manager.id);
    formData.append("description", restaurant.description);

    axios
      .post("http://localhost:8080/api/restaurant/add", formData, {
        headers: {
          Authorization: "Bearer " + restaurant_jwtToken,
        },
      })
      .then((resp) => {
        let response = resp.data;

        if (response.success) {
          toast.success(response.responseMessage, {
            position: "top-center",
            autoClose: 1000,
            hideProgressBar: false,
            closeOnClick: true,
            pauseOnHover: true,
            draggable: true,
            progress: undefined,
          });

          // Update only the restaurant field with the new data from the API response
          restaurantManager.restaurant = response.restaurants[0];
          // Save the updated object back to sessionStorage
          sessionStorage.setItem(
            "active-restaurant",
            JSON.stringify(restaurantManager)
          );
          setTimeout(() => {
            window.location.reload(true);
          }, 2000); // Redirect after 3 seconds
        } else if (!response.success) {
          toast.error(response.responseMessage, {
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
        } else {
          toast.error("It Seems Server is down!!!", {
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
        }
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
        }, 2000); // Redirect after 3 seconds
      });
  };

  const { isLoaded } = useJsApiLoader({
    googleMapsApiKey: process.env.REACT_APP_GOOGLE_MAPS_API_KEY,
  });

  const handleMapClick = (event) => {
    setLatitude(event.latLng.lat());
    setLongitude(event.latLng.lng());
  };

  return (
    <div>
      <div className="mt-2 d-flex align-items-center justify-content-center mb-4">
        <div className="card form-card shadow-lg" style={{ width: "45rem" }}>
          <div className="container-fluid">
            <div
              className="card-header bg-color custom-bg-text mt-2 text-center"
              style={{ borderRadius: "1em", height: "45px" }}
            >
              <h5 className="card-title">Add Restaurant Detail!!!</h5>
            </div>
            <div className="card-body text-color">
              <form className="row g-3">
                <div className="col-md-6 mb-3">
                  <label htmlFor="title" className="form-label">
                    <b>Restaurant Name</b>
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    id="title"
                    name="name"
                    onChange={handleInput}
                    value={restaurant.name}
                  />
                </div>

                <div className="col-md-6 mb-3">
                  <label htmlFor="title" className="form-label">
                    <b>Restaurant Contact</b>
                  </label>
                  <input
                    type="number"
                    className="form-control"
                    id="title"
                    name="managerContact"
                    onChange={handleInput}
                    value={restaurant.managerContact}
                  />
                </div>
                <div className="col-md-6 mb-3">
                  <label htmlFor="description" className="form-label">
                    <b>Restaurant Description</b>
                  </label>
                  <textarea
                    className="form-control"
                    id="description"
                    name="description"
                    rows="3"
                    onChange={handleInput}
                    value={restaurant.description}
                  />
                </div>
                <div className="col-md-6 mb-3">
                  <label htmlFor="description" className="form-label">
                    <b>Restaurant Address</b>
                  </label>
                  <textarea
                    className="form-control"
                    id="address"
                    name="address"
                    rows="3"
                    onChange={handleInput}
                    value={restaurant.address}
                  />
                </div>

                <div className="col-md-6 mb-3">
                  <label htmlFor="title" className="form-label">
                    <b>Restaurant Email Id</b>
                  </label>
                  <input
                    type="email"
                    className="form-control"
                    id="title"
                    name="emailId"
                    onChange={handleInput}
                    value={restaurant.emailId}
                  />
                </div>

                <div className="col-md-6 mb-3">
                  <label className="form-label">
                    <b>Location</b>
                  </label>
                  <select
                    name="locationId"
                    onChange={handleInput}
                    className="form-control"
                  >
                    <option value="">Select Location</option>
                    {locations.map((location) => (
                      <option key={location.id} value={location.id}>
                        {location.city + " - [" + location.downtown + "]"}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="col-md-12 mb-3">
                  <label htmlFor="formFile" className="form-label">
                    <b>Select Image</b>
                  </label>
                  <input
                    className="form-control"
                    type="file"
                    id="formFile"
                    name="image"
                    onChange={(e) => setSelectImage(e.target.files[0])}
                    required
                  />
                </div>

                <div className="col-md-12 mb-3">
                  <label>
                    <b>Select Location on Map</b>
                  </label>
                  {isLoaded ? (
                    <div style={{ height: "300px", width: "100%" }}>
                      <GoogleMap
                        onClick={handleMapClick}
                        mapContainerStyle={{ height: "100%", width: "100%" }}
                        center={{ lat: -34.397, lng: 150.644 }} // Default center
                        zoom={8}
                      >
                        {latitude && longitude && (
                          <Marker
                            position={{ lat: latitude, lng: longitude }}
                          />
                        )}
                      </GoogleMap>
                    </div>
                  ) : (
                    <div>Loading Map...</div>
                  )}
                  <p>
                    Selected Coordinates: {latitude}, {longitude}
                  </p>
                </div>

                <div className="d-flex align-items-center justify-content-center mb-2">
                  <button
                    type="submit"
                    className="btn bg-color custom-bg-text"
                    onClick={saveRestaurant}
                  >
                    Add Restaurant
                  </button>
                  <ToastContainer />
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AddRestaurantForm;
