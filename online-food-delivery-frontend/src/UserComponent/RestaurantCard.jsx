import { Link } from "react-router-dom";
import location from "../images/location.png";

const RestaurantCard = (restaurant) => {
  const descriptionToShow = (description, maxLength) => {
    if (description.length <= maxLength) {
      return description;
    } else {
      const truncatedText = description.substring(0, maxLength);
      return truncatedText + "...";
    }
  };

  return (
    <div className="col">
      <Link
        to={`/user/restaurant/${restaurant.item.id}/detail`}
        class="card restaurant-card rounded-card h-100 shadow-lg"
        style={{ textDecoration: "none" }}
      >
        <div style={{ position: "relative", maxWidth: "100%" }}>
          <img
            src={"http://localhost:8080/api/food/" + restaurant.item.image}
            className="card-img-top rounded d-block"
            alt="img"
            style={{
              maxHeight: "270px",
            }}
          />
          <b
            style={{
              backgroundColor: "#EB455F",
              display: "inline-block",
              borderRadius: "5px",
              padding: "0.2em 0.5em",
              position: "absolute",
              top: "10px", // Adjust top position as needed
              right: "10px", // Adjust right position as needed
              color: "#000000", // Text color
            }}
          >
            {restaurant.item.location.city}
          </b>
        </div>

        <div class="card-body text-color">
          <h5 className="card-title d-flex justify-content-between text-color-second">
            <div>
              <b>{restaurant.item.name}</b>
            </div>
          </h5>
          <p className="card-text mb-3">
            {descriptionToShow(restaurant.item.description, 60)}
          </p>
          <img
            src={location}
            width="23px"
            class="d-inline-block align-top me-2"
            alt=""
          />
          <i className="card-text">{restaurant.item.location.downtown}</i>
        </div>
      </Link>
    </div>
  );
};

export default RestaurantCard;
