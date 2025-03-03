import { Link, useNavigate } from "react-router-dom";
import { ToastContainer, toast } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

const RestaurantHeader = () => {
  let navigate = useNavigate();

  const user = JSON.parse(sessionStorage.getItem("active-restaurant"));
  console.log(user);

  const restaurantLogout = () => {
    toast.success("logged out!!!", {
      position: "top-center",
      autoClose: 1000,
      hideProgressBar: false,
      closeOnClick: true,
      pauseOnHover: true,
      draggable: true,
      progress: undefined,
    });
    sessionStorage.removeItem("active-restaurant");
    sessionStorage.removeItem("restaurant-jwtToken");
    window.location.reload(true);
    setTimeout(() => {
      navigate("/home");
    }, 2000); // Redirect after 3 seconds
  };
  return (
    <ul class="navbar-nav ms-auto mb-2 mb-lg-0 me-5">
      <li class="nav-item dropdown">
        <a
          class="nav-link dropdown-toggle text-color"
          href="#"
          id="navbarDropdown"
          role="button"
          data-bs-toggle="dropdown"
          aria-expanded="false"
        >
          <b> Categories</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li class="nav-item">
            <Link
              to="/category/add"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color"> Add Category</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/restaurant/categories/view"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">All Categories</b>
            </Link>
          </li>
        </ul>
      </li>

      <li class="nav-item dropdown">
        <a
          class="nav-link dropdown-toggle text-color"
          href="#"
          id="navbarDropdown"
          role="button"
          data-bs-toggle="dropdown"
          aria-expanded="false"
        >
          <b> Foods</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li class="nav-item">
            <Link to="/food/add" class="nav-link active" aria-current="page">
              <b className="text-color">Add Food</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/restaurant/food/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">View My Foods</b>
            </Link>
          </li>
        </ul>
      </li>

      <li class="nav-item dropdown">
        <a
          class="nav-link dropdown-toggle text-color"
          href="#"
          id="navbarDropdown"
          role="button"
          data-bs-toggle="dropdown"
          aria-expanded="false"
        >
          <b> Orders</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li class="nav-item">
            <Link
              to="/restaurant/order/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">Restaurant Orders</b>
            </Link>
          </li>
        </ul>
      </li>

      <li class="nav-item dropdown">
        <a
          class="nav-link dropdown-toggle text-color"
          href="#"
          id="navbarDropdown"
          role="button"
          data-bs-toggle="dropdown"
          aria-expanded="false"
        >
          <b> Delivery</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li class="nav-item">
            <Link
              to="/restaurant/delivery/register"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">Register Delivery</b>
            </Link>
          </li>
          <li class="nav-item">
            <Link
              to="/restaurant/delivery-person/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">View Delivery Persons</b>
            </Link>
          </li>
        </ul>
      </li>

      <li class="nav-item dropdown">
        <a
          class="nav-link dropdown-toggle text-color"
          href="#"
          id="navbarDropdown"
          role="button"
          data-bs-toggle="dropdown"
          aria-expanded="false"
        >
          <b> Restaurant</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          {(() => {
            if (!user.restaurant) {
              return (
                <li class="nav-item">
                  <Link
                    to="/restaurant/add"
                    class="nav-link active"
                    aria-current="page"
                  >
                    <b className="text-color">Add Restaurant</b>
                  </Link>
                </li>
              );
            } else {
              return (
                <li class="nav-item">
                  <Link
                    to="/restaurant/detail/view"
                    class="nav-link active"
                    aria-current="page"
                  >
                    <b className="text-color">View Detail</b>
                  </Link>
                </li>
              );
            }
          })()}
        </ul>
      </li>

      <li class="nav-item dropdown">
        <a
          class="nav-link dropdown-toggle text-color"
          href="#"
          id="navbarDropdown"
          role="button"
          data-bs-toggle="dropdown"
          aria-expanded="false"
        >
          <b> Donations</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li class="nav-item">
            <Link
              to="/restaurant/donation/food/add"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">Add Food</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/restaurant/donated/food/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">Available Food</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/restaurant/donations/food/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">Collected Foods</b>
            </Link>
          </li>
        </ul>
      </li>

      <li class="nav-item">
        <Link
          to=""
          class="nav-link active"
          aria-current="page"
          onClick={restaurantLogout}
        >
          <b className="text-color">Logout</b>
        </Link>
        <ToastContainer />
      </li>
    </ul>
  );
};

export default RestaurantHeader;
