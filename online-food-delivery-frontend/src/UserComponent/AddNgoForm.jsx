import { useState, useEffect } from "react";
import axios from "axios";
import { ToastContainer, toast } from "react-toastify";
import { useNavigate } from "react-router-dom";
import { GoogleMap, Marker, useJsApiLoader } from "@react-google-maps/api";

const AddNgoForm = () => {
  const [locations, setLocations] = useState([]);
  const [latitude, setLatitude] = useState("");
  const [longitude, setLongitude] = useState("");
  const [selectedImage, setSelectImage] = useState(null);

  const ngo_manager = JSON.parse(sessionStorage.getItem("active-ngo"));
  const ngo_jwtToken = sessionStorage.getItem("ngo-jwtToken");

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

  const [ngo, setNgo] = useState({
    name: "",
    address: "",
    locationId: "",
    ngoContact: "",
    emailId: "",
    ngoId: "",
    description: "",
  });

  const handleInput = (e) => {
    setNgo({ ...ngo, [e.target.name]: e.target.value });
  };

  const saveNgo = (e) => {
    e.preventDefault();
    if (
      !ngo.name ||
      !ngo.address ||
      !ngo.locationId ||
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
    formData.append("name", ngo.name);
    formData.append("address", ngo.address);
    formData.append("locationId", ngo.locationId);
    formData.append("ngoContact", ngo.ngoContact);
    formData.append("emailId", ngo.emailId);
    formData.append("latitude", latitude);
    formData.append("longitude", longitude);
    formData.append("ngoId", ngo_manager.id);
    formData.append("description", ngo.description);

    axios
      .post("http://localhost:8080/api/ngo/add", formData, {
        headers: {
          Authorization: "Bearer " + ngo_jwtToken,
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

          // Update only the ngo field with the new data from the API response
          ngo_manager.ngo = response.ngos[0];
          // Save the updated object back to sessionStorage
          sessionStorage.setItem("active-ngo", JSON.stringify(ngo_manager));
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
              <h5 className="card-title">Add NGO Detail!!!</h5>
            </div>
            <div className="card-body text-color">
              <form className="row g-3">
                <div className="col-md-6 mb-3">
                  <label htmlFor="title" className="form-label">
                    <b>Ngo Name</b>
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    id="title"
                    name="name"
                    onChange={handleInput}
                    value={ngo.name}
                  />
                </div>

                <div className="col-md-6 mb-3">
                  <label htmlFor="title" className="form-label">
                    <b>Ngo Contact</b>
                  </label>
                  <input
                    type="number"
                    className="form-control"
                    id="title"
                    name="ngoContact"
                    onChange={handleInput}
                    value={ngo.ngoContact}
                  />
                </div>
                <div className="col-md-6 mb-3">
                  <label htmlFor="description" className="form-label">
                    <b>Ngo Description</b>
                  </label>
                  <textarea
                    className="form-control"
                    id="description"
                    name="description"
                    rows="3"
                    onChange={handleInput}
                    value={ngo.description}
                  />
                </div>
                <div className="col-md-6 mb-3">
                  <label htmlFor="description" className="form-label">
                    <b>Ngo Address</b>
                  </label>
                  <textarea
                    className="form-control"
                    id="address"
                    name="address"
                    rows="3"
                    onChange={handleInput}
                    value={ngo.address}
                  />
                </div>

                <div className="col-md-6 mb-3">
                  <label htmlFor="title" className="form-label">
                    <b>Ngo Email Id</b>
                  </label>
                  <input
                    type="email"
                    className="form-control"
                    id="title"
                    name="emailId"
                    onChange={handleInput}
                    value={ngo.emailId}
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
                    onClick={saveNgo}
                  >
                    Add Ngo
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

export default AddNgoForm;
