import { Link, useNavigate } from "react-router-dom";
import { ToastContainer, toast } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

const NgoHeader = () => {
  let navigate = useNavigate();

  const user = JSON.parse(sessionStorage.getItem("active-ngo"));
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
    sessionStorage.removeItem("active-ngo");
    sessionStorage.removeItem("ngo-jwtToken");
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
          <b> Restaurant Donations</b>
        </a>
        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
          <li class="nav-item">
            <Link
              to="/donate/food/view/location"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">View Donated Foods</b>
            </Link>
          </li>

          <li class="nav-item">
            <Link
              to="/ngo/donations/collected/food/all"
              class="nav-link active"
              aria-current="page"
            >
              <b className="text-color">Collected Foods</b>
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
          {(() => {
            if (!user.ngo) {
              return (
                <li class="nav-item">
                  <Link
                    to="/ngo/add"
                    class="nav-link active"
                    aria-current="page"
                  >
                    <b className="text-color">Add Ngo</b>
                  </Link>
                </li>
              );
            } else {
              return (
                <li class="nav-item">
                  <Link
                    to="/ngo/detail/view"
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

export default NgoHeader;
