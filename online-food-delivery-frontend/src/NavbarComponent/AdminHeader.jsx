import { Link, useNavigate } from "react-router-dom";
import { ToastContainer, toast } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

const AdminHeader = () => {
  let navigate = useNavigate();

  const user = JSON.parse(sessionStorage.getItem("active-admin"));
  console.log(user);

  const adminLogout = () => {
    toast.success("logged out!!!", {
      position: "top-center",
      autoClose: 1000,
      hideProgressBar: false,
      closeOnClick: true,
      pauseOnHover: true,
      draggable: true,
      progress: undefined,
    });
    sessionStorage.removeItem("active-admin");
    sessionStorage.removeItem("admin-jwtToken");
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
          <b> Restaurants</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li class="nav-item">
            <Link
              to="/restaurant/pending/"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color"> Pending</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/restaurant/approved"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">Approved</b>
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
          <b> NGO</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li class="nav-item">
            <Link
              to="/ngo/pending/"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color"> Pending</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/ngo/approved"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">Approved</b>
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
          <b> User</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li>
            <Link
              to="/admin/customer/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">View Customers</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/admin/delivery-person/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">All Deliveries</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/admin/restaurant/manager/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">All Managers</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/user/admin/register"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">Register Admin</b>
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
          <b> Location</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li class="nav-item">
            <Link
              to="/location/add"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color"> Add Location</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/location/view/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">All Locations</b>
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
          <b> Food Categories</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          {/* <li class="nav-item">
            <Link
              to="/category/add"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color"> Add Category</b>
            </Link>
          </li> */}

          <li class="nav-item">
            <Link
              to="/admin/category/all"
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
            <Link
              to="/admin/food/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">All Foods</b>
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
              to="/admin/order/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">All Orders</b>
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
          <b> Donations</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li class="nav-item">
            <Link
              to="/admin/restaurant/donations/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">Restaurant Donations</b>
            </Link>
          </li>
        </ul>
      </li>

      <li class="nav-item">
        <Link
          to=""
          class="nav-link active"
          aria-current="page"
          onClick={adminLogout}
        >
          <b className="text-color">Logout</b>
        </Link>
        <ToastContainer />
      </li>
    </ul>
  );
};

export default AdminHeader;
