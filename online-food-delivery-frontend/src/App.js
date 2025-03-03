import { Routes, Route } from "react-router-dom";
import Header from "./NavbarComponent/Header";
import AdminRegisterForm from "./UserComponent/AdminRegisterForm";
import UserLoginForm from "./UserComponent/UserLoginForm";
import UserRegister from "./UserComponent/UserRegister";
import HomePage from "./PageComponent/HomePage";
import AddCategoryForm from "./CategoryComponent/AddCategoryForm";
import AddFoodForm from "./FoodComponent/AddFoodForm";
import Food from "./FoodComponent/Food";
import AddFoodReview from "./ReviewComponent/AddFoodReview";
import GetFoodReviews from "./ReviewComponent/GetFoodReviews";
import RestaurantFoods from "./FoodComponent/RestaurantFoods";
import ViewRestaurantFoods from "./FoodComponent/ViewRestaurantFoods";
import UpdateFoodForm from "./FoodComponent/UpdateFoodForm";
import ViewAllCategories from "./CategoryComponent/ViewAllCategories";
import UpdateCategoryForm from "./CategoryComponent/UpdateCategoryForm";
import ViewAllFoods from "./FoodComponent/ViewAllFoods";
import AddCardDetails from "./OrderComponent/AddCardDetails";
import ViewMyCart from "./CartComponent/ViewMyCart";
import ViewMyOrders from "./OrderComponent/ViewMyOrders";
import ViewAllOrders from "./OrderComponent/ViewAllOrders";
import ViewRestaurantDeliveryPerson from "./UserComponent/ViewRestaurantDeliveryPerson";
import ViewRestaurantOrders from "./OrderComponent/ViewRestaurantOrders";
import ViewAllRestaurants from "./UserComponent/ViewAllRestaurants";
import ViewAllDeliveryPersons from "./UserComponent/ViewAllDeliveryPersons";
import ViewAllCustomers from "./UserComponent/ViewAllCustomers";
import ViewDeliveryOrders from "./OrderComponent/ViewDeliveryOrders";
import AddLocation from "./LocationComponents/AddLocation";
import AddRestaurantForm from "./UserComponent/AddRestaurantForm";
import ViewAllLocations from "./LocationComponents/ViewAllLocations";
import RestaurantDetail from "./UserComponent/RestaurantDetail";
import ViewRestaurantCategories from "./CategoryComponent/ViewRestaurantCategories";
import ViewPendingRestaurants from "./UserComponent/ViewPendingRestaurants";
import ViewApprovedRestaurants from "./UserComponent/ViewApprovedRestaurants";
import AddDeliveryAddress from "./UserComponent/AddDeliveryAddress";
import ViewDeliveryAddress from "./UserComponent/ViewDeliveryAddress";
import PaypalResponse from "./UserComponent/PaypalResponse";
import MyWallet from "./UserComponent/MyWallet";
import DeliveryRoute from "./OrderComponent/DeliveryRoute";
import AddNgoForm from "./UserComponent/AddNgoForm";
import NgoDetail from "./UserComponent/NgoDetail";
import ViewPendingNgos from "./UserComponent/ViewPendingNgos";
import ViewApprovedNgos from "./UserComponent/ViewApprovedNgos";
import ViewDonatedFoodsByLocation from "./UserComponent/ViewDonatedFoodsByLocation";
import AddDonationFood from "./FoodComponent/AddDonationFood";
import ViewRestaurantDonationAvailableFoods from "./UserComponent/ViewRestaurantDonationAvailableFoods";
import ViewRestaurantDonationCollectedFoods from "./UserComponent/ViewRestaurantDonationCollectedFoods";
import ViewNgoCollectedFoods from "./UserComponent/ViewNgoCollectedFoods";
import ViewAllDonations from "./UserComponent/ViewAllDonations";

function App() {
  return (
    <div>
      <Header />
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/home" element={<HomePage />} />
        <Route path="/user/admin/register" element={<AdminRegisterForm />} />
        <Route path="/user/login" element={<UserLoginForm />} />
        <Route path="/user/customer/register" element={<UserRegister />} />
        <Route path="/user/restaurant/register" element={<UserRegister />} />
        <Route
          path="/restaurant/delivery/register"
          element={<UserRegister />}
        />
        <Route path="/user/ngo/register" element={<UserRegister />} />
        <Route
          path="/food/category/:categoryId/:categoryName"
          element={<HomePage />}
        />
        <Route path="/category/add" element={<AddCategoryForm />} />
        <Route path="/food/add" element={<AddFoodForm />} />
        <Route path="/food/:foodId/category/:categoryId" element={<Food />} />
        <Route path="/food/:foodId/review/add" element={<AddFoodReview />} />
        <Route path="/food/review/fetch" element={<GetFoodReviews />} />
        <Route
          path="/user/restaurant/:restaurantId/detail"
          element={<RestaurantFoods />}
        />
        <Route
          path="/food/restaurant/:restaurantId/:restaurantName/category/:categoryId/:categoryName"
          element={<RestaurantFoods />}
        />
        <Route path="/restaurant/food/all" element={<ViewRestaurantFoods />} />
        <Route path="/restaurant/food/update" element={<UpdateFoodForm />} />
        <Route path="/admin/category/all" element={<ViewAllCategories />} />
        <Route path="/admin/category/update" element={<UpdateCategoryForm />} />
        <Route path="/admin/food/all" element={<ViewAllFoods />} />
        <Route path="/customer/order/payment" element={<AddCardDetails />} />
        <Route path="/customer/cart" element={<ViewMyCart />} />
        <Route path="/customer/order" element={<ViewMyOrders />} />
        <Route path="/admin/order/all" element={<ViewAllOrders />} />
        <Route
          path="/restaurant/delivery-person/all"
          element={<ViewRestaurantDeliveryPerson />}
        />
        <Route
          path="/restaurant/order/all"
          element={<ViewRestaurantOrders />}
        />
        <Route
          path="/admin/restaurant/manager/all"
          element={<ViewAllRestaurants />}
        />
        <Route
          path="/admin/delivery-person/all"
          element={<ViewAllDeliveryPersons />}
        />
        <Route path="/admin/customer/all" element={<ViewAllCustomers />} />
        <Route
          path="/delivery-person/order/all"
          element={<ViewDeliveryOrders />}
        />
        <Route path="/location/add" element={<AddLocation />} />
        <Route path="/location/view/all" element={<ViewAllLocations />} />
        <Route path="/restaurant/add" element={<AddRestaurantForm />} />
        <Route path="/restaurant/detail/view" element={<RestaurantDetail />} />
        <Route
          path="/restaurant/categories/view"
          element={<ViewRestaurantCategories />}
        />
        <Route
          path="/restaurant/pending"
          element={<ViewPendingRestaurants />}
        />
        <Route
          path="/restaurant/approved"
          element={<ViewApprovedRestaurants />}
        />
        <Route path="/delivery/address/add" element={<AddDeliveryAddress />} />
        <Route
          path="/delivery/address/view"
          element={<ViewDeliveryAddress />}
        />
        <Route path="/customer/wallet" element={<MyWallet />} />
        <Route path="/customer/wallet/update/cancel" element={<MyWallet />} />

        <Route
          path="/customer/wallet/update/response"
          element={<PaypalResponse />}
        />

        <Route
          path="/delivery/route/:latitude/:longitude"
          element={<DeliveryRoute />}
        />
        <Route path="/ngo/add" element={<AddNgoForm />} />
        <Route path="/ngo/detail/view" element={<NgoDetail />} />
        <Route path="/ngo/pending" element={<ViewPendingNgos />} />
        <Route path="/ngo/approved" element={<ViewApprovedNgos />} />
        <Route
          path="/donate/food/view/location"
          element={<ViewDonatedFoodsByLocation />}
        />
        <Route
          path="/donate/food/view/location"
          element={<ViewDonatedFoodsByLocation />}
        />
        <Route
          path="/restaurant/donation/food/add"
          element={<AddDonationFood />}
        />

        <Route
          path="/restaurant/donated/food/all"
          element={<ViewRestaurantDonationAvailableFoods />}
        />
        <Route
          path="/restaurant/donations/food/all"
          element={<ViewRestaurantDonationCollectedFoods />}
        />
        <Route
          path="/ngo/donations/collected/food/all"
          element={<ViewNgoCollectedFoods />}
        />
        <Route
          path="/admin/restaurant/donations/all"
          element={<ViewAllDonations />}
        />
      </Routes>
    </div>
  );
}

export default App;
