import React, { useState, useEffect } from "react";
import { useParams } from "react-router-dom";
import axios from "axios";
import FoodCard from "../FoodComponent/FoodCard";

const RestaurantFoods = () => {
  const [categories, setCategories] = useState([]);

  const [categoryId, setCategoryId] = useState("");

  const [tempCategoryId, setTempCategoryId] = useState("");

  const [foodName, setFoodName] = useState("");
  const [tempFoodName, setTempFoodName] = useState("");

  const { restaurantId } = useParams();

  const [restaurant, setRestaurant] = useState({
    location: {
      city: "",
      downtown: "",
    },
  });
  const [foods, setFoods] = useState([]);

  const searchByCategory = (e) => {
    e.preventDefault();
    setCategoryId(tempCategoryId);
    setTempCategoryId("");
    setTempFoodName("");
    setFoodName("");
  };

  const searchByFoodName = (e) => {
    e.preventDefault();
    setFoodName(tempFoodName);

    setTempFoodName("");
    setTempCategoryId("");
    setCategoryId("");
  };

  useEffect(() => {
    const getRestaurantFoods = async () => {
      if (categoryId === "" && foodName === "") {
        const res = await retrieveRestaurantFooods();
        if (res) {
          setFoods(res.foods);
        }
      } else if (categoryId === "" && foodName !== "") {
        const res = await retrieveRestaurantFooodsByFoodName();
        if (res) {
          setFoods(res.foods);
        }
      } else if (categoryId !== "" && foodName === "") {
        const res = await retrieveRestaurantFooodsByFoodCategory();
        if (res) {
          setFoods(res.foods);
        }
      }
    };
    const getAllCategories = async () => {
      const resCategory = await retrieveAllCategories();
      if (resCategory) {
        setCategories(resCategory.categories);
      }
    };

    const getRestaurantDetail = async () => {
      const res = await retrieveRestaurantByID();
      if (res) {
        setRestaurant(res.restaurants[0]);
      }
    };

    getRestaurantDetail();
    getAllCategories();
    getRestaurantFoods();
  }, [restaurantId, foodName, categoryId]);

  const retrieveRestaurantByID = async () => {
    const response = await axios.get(
      "http://localhost:8080/api/restaurant/fetch/id-wise?restaurantId=" +
        restaurantId,
      {
        headers: {
          //      Authorization: "Bearer " + admin_jwtToken, // Replace with your actual JWT token
        },
      }
    );
    console.log(response.data);
    return response.data;
  };

  const retrieveAllCategories = async () => {
    const response = await axios.get(
      "http://localhost:8080/api/category/fetch/restaurant-wise?restaurantId=" +
        restaurantId
    );
    return response.data;
  };

  const retrieveRestaurantFooods = async () => {
    const response = await axios.get(
      `http://localhost:8080/api/food/fetch/restaurant-wise?restaurantId=${restaurantId}`
    );
    return response.data;
  };

  const retrieveRestaurantFooodsByFoodCategory = async () => {
    const response = await axios.get(
      `http://localhost:8080/api/food/fetch/restaurant-wise/category-wise?restaurantId=${restaurantId}&categoryId=${categoryId}`
    );
    return response.data;
  };

  const retrieveRestaurantFooodsByFoodName = async () => {
    const response = await axios.get(
      `http://localhost:8080/api/food/search/restaurant-wise?restaurantId=${restaurantId}&foodName=${foodName}`
    );
    return response.data;
  };

  return (
    <div className="container-fluid mb-2">
      <div
        className="bg-color custom-bg-text mt-2 d-flex justify-content-center align-items-center"
        style={{
          borderRadius: "1em",
          height: "38px",
        }}
      >
        <h5 class="card-title ms-3">Restaurant Detail</h5>
      </div>

      <div className="mt-2">
        <div className="card shadow-lg p-4">
          <div className="row">
            {/* Image on the left side */}
            <div className="col-md-4 d-flex justify-content-center">
              <img
                src={"http://localhost:8080/api/food/" + restaurant.image}
                className="img-fluid rounded"
                alt={restaurant.name}
                style={{
                  maxHeight: "200px",
                  objectFit: "cover",
                }}
              />
            </div>

            {/* Details on the right side */}
            <div className="col-md-8">
              <h5 className="text-uppercase fw-bold text-color-second mb-3">
                {restaurant.name}
              </h5>
              <div className="row">
                {/* First column of details */}
                <div className="col-md-6">
                  <p>
                    <b>Description: </b>
                    {restaurant.description}
                  </p>
                  <p>
                    <b>Location: </b>
                    {restaurant.address}
                  </p>
                </div>

                {/* Second column of details */}
                <div className="col-md-6">
                  <p>
                    <b>Email: </b>
                    {restaurant.emailId}
                  </p>

                  <p>
                    <b>City: </b>
                    {restaurant.location.city}
                  </p>
                  <p>
                    <b>Downtown: </b>
                    {restaurant.location.downtown}
                  </p>
                  <p>
                    <b>Status: </b>
                    {restaurant.status}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <h2 className="text-center text-color-second mt-3">
        <b> Available Foods</b>
      </h2>

      <div className="d-flex aligns-items-center justify-content-center mt-3">
        <div className="row">
          <div className="col-auto">
            <form class="row g-3">
              <div class="col-auto">
                <input
                  type="text"
                  className="form-control"
                  id="city"
                  name="foodName"
                  onChange={(e) => setTempFoodName(e.target.value)}
                  value={tempFoodName}
                  placeholder="Search Food here..."
                />
              </div>

              <div class="col-auto">
                <button
                  type="submit"
                  class="btn bg-color custom-bg-text mb-3"
                  onClick={searchByFoodName}
                >
                  Search
                </button>
              </div>
            </form>
          </div>

          <div className="col-auto">
            <form className="row g-3 me-2">
              <div className="col-auto">
                <select
                  onChange={(e) => setTempCategoryId(e.target.value)}
                  className="form-control"
                  required
                >
                  <option value="">Select Category</option>
                  {categories.map((category) => (
                    <option key={category.id} value={category.id}>
                      {category.name}
                    </option>
                  ))}
                </select>
              </div>
              <div className="col-auto">
                <button
                  type="submit"
                  className="btn bg-color custom-bg-text mb-3"
                  onClick={searchByCategory}
                >
                  Search
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <div className="col-md-12 mt-3">
        <div className="row row-cols-1 row-cols-md-4 g-4">
          {foods.map((food) => {
            return <FoodCard item={food} key={food.id} />;
          })}
        </div>
      </div>
    </div>
  );
};

export default RestaurantFoods;
