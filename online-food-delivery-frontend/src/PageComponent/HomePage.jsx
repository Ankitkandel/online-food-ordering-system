import React, { useState, useEffect } from "react";
import { useParams } from "react-router-dom";
import axios from "axios";
import Carousel from "./Carousel";
import Footer from "../NavbarComponent/Footer";
import RestaurantCard from "../UserComponent/RestaurantCard";

const HomePage = () => {
  const [allLocations, setAllLocations] = useState([]);

  const [locationId, setLocationId] = useState("");

  const [tempLocationId, setTempLocationId] = useState("");

  const [restaurants, setRestaurants] = useState([]);

  useEffect(() => {
    const getAllLocation = async () => {
      const allLocations = await retrieveAllLocation();
      if (allLocations) {
        setAllLocations(allLocations.locations);
      }
    };

    const getAllRestaurants = async () => {
      if (locationId === "" || locationId === "0") {
        const res = await retrieveAllRestaurants();
        if (res) {
          setRestaurants(res.restaurants);
        }
      } else {
        const res = await retrieveAllRestaurantsByLocation();
        if (res) {
          setRestaurants(res.restaurants);
        }
      }
    };
    getAllRestaurants();
    getAllLocation();
  }, [locationId]);

  const retrieveAllLocation = async () => {
    const response = await axios.get(
      "http://localhost:8080/api/location/fetch/all"
    );
    console.log(response.data);
    return response.data;
  };

  const retrieveAllRestaurants = async () => {
    const response = await axios.get(
      "http://localhost:8080/api/restaurant/fetch/all"
    );
    console.log(response.data);
    return response.data;
  };

  const retrieveAllRestaurantsByLocation = async () => {
    const response = await axios.get(
      "http://localhost:8080/api/restaurant/fetch/location-wise?locationId=" +
        locationId
    );
    console.log(response.data);
    return response.data;
  };

  const searchByLocation = (e) => {
    e.preventDefault();
    setLocationId(tempLocationId);
    setTempLocationId("");
  };

  return (
    <div className="container-fluid mb-2">
      {/* <Carousel /> */}

      <div className="d-flex aligns-items-center justify-content-center mt-3">
        <div className="row">
          <div className="d-flex align-items-end">
            <form className="row g-3 me-2">
              <div className="col-auto">
                <select
                  onChange={(e) => setTempLocationId(e.target.value)}
                  className="form-control"
                  required
                >
                  <option value="0">Select Location</option>
                  {allLocations.map((location) => (
                    <option key={location.id} value={location.id}>
                      {location.city + " [" + location.downtown + "]"}
                    </option>
                  ))}
                </select>
              </div>
              <div className="col-auto">
                <button
                  type="submit"
                  className="btn bg-color custom-bg-text mb-3"
                  onClick={searchByLocation}
                >
                  Search
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <div className="col-md-12 mt-3 mb-5">
        <div className="row row-cols-1 row-cols-md-4 g-4">
          {restaurants.map((restaurant) => {
            return <RestaurantCard item={restaurant} key={restaurant.id} />;
          })}
        </div>
      </div>
      <hr />
      <Footer />
    </div>
  );
};

export default HomePage;
