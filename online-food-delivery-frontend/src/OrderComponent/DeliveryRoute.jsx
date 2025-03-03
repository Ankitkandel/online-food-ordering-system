import React, { useEffect, useRef, useState } from "react";
import {
  Box,
  Button,
  ButtonGroup,
  Flex,
  HStack,
  IconButton,
  SkeletonText,
  Text,
} from "@chakra-ui/react";
import { FaLocationArrow } from "react-icons/fa";
import {
  useJsApiLoader,
  GoogleMap,
  Marker,
  DirectionsRenderer,
} from "@react-google-maps/api";
import { useParams } from "react-router-dom";

function DeliveryRoute() {
  const { latitude, longitude } = useParams(); // Get latitude and longitude from URL parameters
  const customerLat = parseFloat(latitude); // Convert latitude to float
  const customerLng = parseFloat(longitude); // Convert longitude to float

  const { isLoaded } = useJsApiLoader({
    googleMapsApiKey: process.env.REACT_APP_GOOGLE_MAPS_API_KEY,
    libraries: ["places"],
  });

  const [map, setMap] = useState(null);
  const [directionsResponse, setDirectionsResponse] = useState(null);
  const [distance, setDistance] = useState("");
  const [duration, setDuration] = useState("");
  const [currentPosition, setCurrentPosition] = useState(null);
  const [intervalId, setIntervalId] = useState(null);

  // Fetch current location
  useEffect(() => {
    getCurrentPosition();
    const id = setInterval(getCurrentPosition, 30000); // Update every minute
    setIntervalId(id);

    return () => clearInterval(id);
  }, []);

  // Calculate route based on current location and customer location
  useEffect(() => {
    if (currentPosition && isLoaded) {
      calculateRoute();
    }
  }, [currentPosition, isLoaded]);

  const getCurrentPosition = () => {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (position) => {

          console.log(position.coords.latitude);
          console.log(position.coords.longitude);
          setCurrentPosition({
            lat: position.coords.latitude,
            lng: position.coords.longitude,
          });
        },
        () => {
          alert("Could not get location. Please allow location access.");
        }
      );
    } else {
      alert("Geolocation is not supported by this browser.");
    }
  };

  async function calculateRoute() {
    if (!currentPosition || !isLoaded) return;

    const directionsService = new window.google.maps.DirectionsService();
    try {
      const results = await directionsService.route({
        origin: currentPosition,
        destination: { lat: customerLat, lng: customerLng },
        travelMode: window.google.maps.TravelMode.DRIVING,
      });

      if (results.routes.length > 0) {
        setDirectionsResponse(results);
        setDistance(results.routes[0].legs[0].distance.text);
        setDuration(results.routes[0].legs[0].duration.text);
      } else {
        console.error("No routes found");
        // Optionally set directionsResponse to null or provide a message to the user
      }
    } catch (error) {
      console.error("Error fetching directions:", error);
      alert("Could not find a route. Please check the origin and destination.");
    }
  }

  if (!isLoaded) {
    return <SkeletonText />;
  }

  return (
    <Flex
      position="relative"
      flexDirection="column"
      alignItems="center"
      h="100vh"
      w="100vw"
    >
      <Box position="absolute" left={0} top={0} h="100%" w="100%">
        <GoogleMap
          center={currentPosition || { lat: customerLat, lng: customerLng }}
          zoom={15}
          mapContainerStyle={{ width: "100%", height: "100%" }}
          options={{
            zoomControl: false,
            streetViewControl: false,
            mapTypeControl: false,
            fullscreenControl: false,
          }}
          onLoad={(map) => setMap(map)}
        >
          {currentPosition && <Marker position={currentPosition} />}
          {directionsResponse && (
            <DirectionsRenderer directions={directionsResponse} />
          )}
        </GoogleMap>
      </Box>
      <Box
        p={4}
        borderRadius="lg"
        m={4}
        bgColor="white"
        shadow="base"
        minW="container.md"
        zIndex="1"
      >
        <HStack spacing={4} mt={4} justifyContent="space-between">
          <Text>Distance: {distance}</Text>
          <Text>Duration: {duration}</Text>
          <IconButton
            aria-label="center map"
            icon={<FaLocationArrow />}
            isRound
            onClick={() => {
              map.panTo(
                currentPosition || { lat: customerLat, lng: customerLng }
              );
              map.setZoom(15);
            }}
          />
        </HStack>
      </Box>
    </Flex>
  );
}

export default DeliveryRoute;
