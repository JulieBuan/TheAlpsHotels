@file:OptIn(ExperimentalMaterial3Api::class)

package ph.edu.comteq.thealpshotels

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.createGraph
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.gson.Gson
import ph.edu.comteq.thealpshotels.ui.theme.TheAlpsHotelsTheme
import kotlin.math.round


class MainActivity : ComponentActivity() {
    fun onCreate(savedInstanceState: Bundle?, navGraph: NavGraph) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val navGraph = navController.createGraph(startDestination = "Homepage"){
                    composable("homepage"){ Homepage(Homepage, navController)}
                    composable("HotelCard"){ HotelCard(navController)}
                    composable("ProfileDetails/{HotelId}",
            }))
            var selectedDestination by remember { mutableStateOf(0) }
            selectedDestination = when (currentRoute){
                "homepage" -> 0
                "profiledetails" -> 1
                else -> 0
            }
            TheAlpsHotelsTheme {
                Scaffold(
                    Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = { "The Alps Hotel" },
                        )

                        IconButton(
                            onClick = { navController.navigateUp() }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null

                            )
                            Row (
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ){

                            }
                            IconButton(
                                    onClick =  {  }
                                    ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "User Icon",
                                    modifier = Modifier.width(40.dp),

                                    )}

                        }

                    }) { innerPadding ->
                    NavHost(
                        navController = navController,
                        graph = navGraph,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Homepage(name: Unit, modifier: Modifier = Modifier, navController: NavController) {

    val context = LocalContext.current
    var hotels by remember { mutableStateOf(emptyList<Hotel>()) }
        var searchQuery by remember { mutableStateOf("") }
    val filteredHotels = hotels.filter {
        it.hotel_name.contains(searchQuery, ignoreCase = true)
    }
    //load json data
    LaunchedEffect(Unit) {
        val json = context.assets.open("hotels.json")
            .bufferedReader()
            .use {it.readText()  }
        val  gson = Gson()
        val hotelArray = gson.fromJson(json, Array<Hotel>::class.java)
        hotelArray.toList().also { hotels = it }


    }
    //main container
    Column (
        modifier = modifier
    ){
        //header
        Row (
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){

            Row {

            //left side: title and logo
            Text(
                text = "The Alps Hotel",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                        modifier = modifier
            )
            Image(
        painter = painterResource(R.drawable.france_national_flag),
        contentDescription = "france national flag",
                modifier = Modifier.width(40.dp)
                    .padding(top = 12.dp)

            )
            }
            //right side: user icon

        }}
        //search box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {searchQuery = it},
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = {Text( "Search")},
            singleLine = true,

        )
        //hotel list
        LazyColumn (modifier = Modifier.fillMaxSize()){
            items(filteredHotels){ hotel ->
                HotelCard(hotel)


            }
        }
    }




@Composable
fun HotelCard(hotel: Hotel) {
    val stars = hotel.hotel_rating
    val rounded = round(stars).toInt()
    Card(

        modifier = Modifier.fillMaxWidth()
            .padding(16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("file://android_asset/${hotel.hotel_cover_image}")
                    .crossfade(true)
                    .build(),
                contentDescription = hotel.hotel_name,
                placeholder = painterResource(R.drawable.ic_launcher_background),
                modifier = Modifier.size(120.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            //hotel Info
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 14.dp)
            ) {
                Text(
                    text = hotel.hotel_name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        hotel.hotel_rating.toString(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold

                    )
                    //stars
                    //TODO: yung star dapat di static kukunin sya sa hotel json
                    repeat(rounded) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "stars",
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFFFFC107)
                        )
                    }
                }
                Text(
                    text = "${hotel.hotel_to_ski_distance} km to ski lift",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}}
@Composable
fun ProfileDetails(name: String, modifier: Modifier = Modifier, navController: Any) {

    Column (
        modifier = modifier
    ){
        Text(
            text = "Julie Anne Quiocho",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = modifier
        )
    }}
//@Preview(showBackground = true)
//@Composable
//fun HomepagePreview() {
//    TheAlpsHotelsTheme {
//        Homepage("",)
//    }
//}