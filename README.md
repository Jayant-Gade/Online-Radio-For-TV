
<a id="readme-top"></a>



<div align="center">
  
[![Contributors][contributors-shield]][contributors-url]
[![Forks][forks-shield]][forks-url]
[![Stargazers][stars-shield]][stars-url]
[![Issues][issues-shield]][issues-url]
[![GPL-3.0 License][license-shield]][license-url]

</div>
<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/Jayant-Gade/Online-Radio-For-TV">
    <img src="app/src/main/ic_launcher-playstore.png" alt="Logo" width="80" height="80">
  </a>

  <h3 align="center">Online-Radio-For-TV</h3>

  <p align="center">
    An awesome and SImple Radio app made for TVs!
    <br />
    <!--
    <a href="https://github.com/Jayant-Gade/Online-Radio-For-TV"><strong>Explore the docs »</strong></a>
    <br />
    <br />
    <a href="https://github.com/Jayant-Gade/Online-Radio-For-TV">View Demo</a>
    &middot;-->
    <a href="https://github.com/Jayant-Gade/Online-Radio-For-TV/issues/new?labels=bug">Report Bug</a>
    &middot;
    <a href="https://github.com/Jayant-Gade/Online-Radio-For-TV/issues/new?labels=enhancement">Request Feature</a>
  </p>
</div>

<h3 align="center">Note:- Readme will be updated in future.</h3>
<!-- TABLE OF CONTENTS -->
<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
      </ul>
    </li>
    <!--<li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>-->
    <li><a href="#usage">Usage</a></li>
    <li><a href="#roadmap">Roadmap</a></li><!--
    <li><a href="#contributing">Contributing</a></li>-->
    <li><a href="#license">License</a></li>
    <!--<li><a href="#contact">Contact</a></li>-->
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>



<!-- ABOUT THE PROJECT -->
## <img align="left" src="images/about.svg" width="30" alt="about" /> About The Project


This is a simple radio app which is designed to work on Android TVs using D-pad on remotes.
<table >
  <tr><td width="700" align="center">Android TV </td></tr>
  <tr><td width="700">
<img src="images/remote-control.svg" width="33%" height="50" alt="Remote" />
 <img src="images/tv.svg" width="32%" height="50" alt="TV" />
 <img src="images/direction.svg" width="32%" height="50" alt="D-Pad" />
 </td></tr>
  <tr><td width="700">
<img src="images/product-1.jpg" alt="TV Screenshot" />
  </td></tr></table>
</br>

>This app is also compatible with other android devices.

<table><tr><td align="center" width="225"> Android Smartphone </td></tr>
  <tr><td align="center" width="225">
  <img src="images/touch-screen-phone.svg" width="50" height="50" alt="Touch" />
</td></tr>
  <tr><td width="225">
<img src="images/product-2.jpg" alt="Phone Screenshot" />
  </td></tr></table>


### <img align="left" src="images/bulb-on.svg" width="28" alt="Bulb" /> <ins>Inspiration</ins>

I was searching a radio app which would work on my Android TV and would be able to search any radio station and bookmark them for future. It should also be simple enough to be used by anyone and `Be navigable using D-pad of remote`.

But i did not found any app to my liking that would work like i wanted to so i started making this app.

This app is made with Android TVs in mind as well as its simplicity in usability with little to no learning curve.




<p align="right">(<a href="#readme-top">back to top</a>)</p>



## <img align="left" src="images/tools.svg" width="30" alt="Tools" /> Built With

<img src="https://img.shields.io/badge/Kotlin-%237F52FF.svg?logo=kotlin&logoColor=white" width="100" alt="Kotlin Badge">

<!--[![Kotlin][Kotlin-icon]][Kotlin-url]-->


<!-- GETTING STARTED 
## Getting Started

This is an example of how you may give instructions on setting up your project locally.
To get a local copy up and running follow these simple example steps.

### Prerequisites



### Installation



<p align="right">(<a href="#readme-top">back to top</a>)</p>


-->


## <img align="left" src="images/remote-control-2.svg" width="30" alt="Remote Usage" /> Usage

Here are some usage examples done on an Android TV.

Note:-Some features like Indian Default Stations was removed but will come in future.
<table><tr><td>
  
### <img align="left" src="images/direction.svg" width="30" alt="D-Pad" />  <ins>Navigation Using D-Pad</ins>
* Navigation using D-Pad.
* Click to play highlighted station.
* Click same station again to pause playback.
<img src="images/navigation.gif" alt="TV Naviation" />
  
</td></tr>
  
<tr><td>

### <img align="left" src="images/search.svg" width="30" alt="Search" />  <ins>Search Public Stations online</ins>
* Click on search to search for station name.
* Click on station to add to Favorites/Recent section.
<img src="images/search.gif" alt="TV Searching" />
</td></tr>

<tr><td>
  
### <img align="left" src="images/menu.svg" width="30" alt="Menu" />  <ins>Context Menu For Fav/Recent</ins>
* Click and hold stations to show context menu.
* ~~Change server of some default stations.~~
* Can delete and show info while playing.
<img src="images/saved-context.gif" alt="TV Context Menu" />

</td></tr></table>

### <img align="left" src="images/menu.svg" width="30" alt="Config" />  <ins>Import Custom Station Config (JSON)</ins>
* Click **Import Station Set (.json)** above Favorites/Recents to load a custom section (can be toggled in Settings).
* Stations sharing the same `name` are grouped into a single button (positioned at the first occurrence) with a **Change Server** option in the long-press context menu, showing `subname` in brackets and in the server list.

```json
{
  "sectionTitle": "Indian Radio Stations",
  "sectionIconUrl": "https://example.com/section-icon.png",
  "stations": [
    {
      "name": "Radio City Freedom",
      "subname": "",
      "iconUrl": "https://example.com/radio-city-freedom.png",
      "streamUrl": "https://stream.example.com/rcf",
      "row": 1,
      "country": "India",
      "tags": "Indian Music",
      "language": "Hindi"
    },
    {
      "name": "Big FM",
      "subname": "Mumbai",
      "iconUrl": "https://example.com/big-fm.png",
      "streamUrl": "https://stream.example.com/bigfm",
      "row": 1,
      "country": "India",
      "tags": "Bollywood",
      "language": "Marathi"
    },
    {
      "name": "Vividh Bharati",
      "subname": "All India",
      "iconUrl": "https://example.com/vividh-bharati.png",
      "streamUrl": "https://stream.example.com/vb-allindia",
      "row": 2,
      "country": "India",
      "tags": "Classic, All India Radio",
      "language": "Hindi"
    },
    {
      "name": "Vividh Bharati",
      "subname": "Nagpur",
      "iconUrl": "https://example.com/vividh-bharati.png",
      "streamUrl": "https://stream.example.com/vb-nagpur",
      "row": 2,
      "country": "India",
      "tags": "Regional, All India Radio",
      "language": "Marathi"
    }
  ]
}
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>



## <img align="left" src="images/roadmap-timeline.svg" width="30" alt="Roadmap" /> Roadmap

- [x] ~~Add Menu to change Language/Location of Default radio stations (Like Vividh Bharati-s2).~~
- [x] Add more info when holding station in Fav/Recent.
- [x] ~~Add context menu for Default Radio stations.~~
- [x] Add settings for customisation.
- [ ] Record button.
- [ ] Display off button.
- [ ] Add animations like
  - [x] Loading Animation over clicked station.
  - [x] Clicking animation on stations.
  - [ ] Popping out info panel Animation.
  - [ ] Idle animation then display off.
  

See the [open issues](https://github.com/Jayant-Gade/Online-Radio-For-TV/issues) for a full list of proposed features (and known issues).

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- CONTRIBUTING 
## Contributing


### Top contributors:



<p align="right">(<a href="#readme-top">back to top</a>)</p>
-->


<!-- LICENSE -->
## <img align="left" src="images/license.svg" width="30" alt="License" /> License

Distributed under the GNU General Public License v3.0 License. See `LICENSE` for more information.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## :warning: Disclaimer

This application uses publicly available radio streams and station metadata (including logos) retrieved from third-party services such as RadioBrowser.

All station logos, names, data and trademarks are sourced from third parties and belong to their respective owners.

This app is not affiliated with, endorsed by, or officially connected to any of the radio stations listed.

The author of this app is not responsible for the accuracy, availability, or content of the stations and entries shown in the app, as this information is maintained by the community.

This app does not host or provide any streaming links or URLs. Users are solely responsible for how they use the app and any content they access through it.

<!-- CONTACT -->
## <img align="left" src="images/telephone.svg" width="30" alt="Telephone" /> Contact

Jayant Gade - jayantgade75@gmail.com

Project Link: [https://github.com/Jayant-Gade/Online-Radio-For-TV](https://github.com/Jayant-Gade/Online-Radio-For-TV)

<p align="right">(<a href="#readme-top">back to top</a>)</p>


<!-- ACKNOWLEDGMENTS -->
## :star2: Acknowledgments


* [Radio Browser API](https://www.radio-browser.info/)
* [Best-README-Template](https://github.com/othneildrew/Best-README-Template)
* [SVGOMG](https://github.com/jakearchibald/svgomg)
* [Img Shields](https://shields.io)
* [SVG Repo](https://www.svgrepo.com/)
* [md-badges](https://github.com/inttter/md-badges)

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- MARKDOWN LINKS & IMAGES -->
<!-- https://www.markdownguide.org/basic-syntax/#reference-style-links -->
[contributors-shield]: https://img.shields.io/github/contributors/Jayant-Gade/Online-Radio-For-TV.svg?style=for-the-badge
[contributors-url]: https://github.com/Jayant-Gade/Online-Radio-For-TV/graphs/contributors
[forks-shield]: https://img.shields.io/github/forks/Jayant-Gade/Online-Radio-For-TV.svg?style=for-the-badge
[forks-url]: https://github.com/Jayant-Gade/Online-Radio-For-TV/network/members
[stars-shield]: https://img.shields.io/github/stars/Jayant-Gade/Online-Radio-For-TV.svg?style=for-the-badge
[stars-url]: https://github.com/Jayant-Gade/Online-Radio-For-TV/stargazers
[issues-shield]: https://img.shields.io/github/issues/Jayant-Gade/Online-Radio-For-TV.svg?style=for-the-badge
[issues-url]: https://github.com/Jayant-Gade/Online-Radio-For-TV/issues
[license-shield]: https://img.shields.io/github/license/Jayant-Gade/Online-Radio-For-TV.svg?style=for-the-badge
[license-url]: https://github.com/Jayant-Gade/Online-Radio-For-TV/blob/master/LICENSE.txt
[linkedin-shield]: https://img.shields.io/badge/-LinkedIn-black.svg?style=for-the-badge&logo=linkedin&colorB=555
[linkedin-url]: https://linkedin.com/in/othneildrew

[Kotlin-url]: https://developer.android.com/kotlin/
[Kotlin-icon]: https://img.shields.io/badge/Kotlin-%237F52FF.svg?logo=kotlin&logoColor=white


