let alternateLanguish = new Map([]);
let activeAlt = '';
let activeAddressList = [];
let tempContact;
setInterval(getContacts, delayContacts);
async function menuFunc3100(uuidUser, name, attention) {
    activeAlt = '';
    alternateLanguish.clear();
    activeAddressList = [];
    console.log("Contacts are painted");
    document.getElementById("mainPanel").innerHTML = `<div style="vertical-align: top;"><div style="text-shadow: -1px -1px 0 #f1f1f1,
                            1px -1px 0 #f1f1f1,
                            -1px  1px 0 #f1f1f1,
                            1px  1px 0 #f1f1f1,
                            0 -1px 0 #f1f1f1,
                            0  1px 0 #f1f1f1,
                            -1px  0 0 #f1f1f1,
                            1px  0 0 #f1f1f1;
                            padding-right: 0;padding-left:0;text-align: center; color: chocolate;font-family: 'Times New Roman',serif; font-size: 18px; font-style:italic" id="commun-title">${globalTexts.get(3101)}</div>
        <div class="container-fluid row" style=" margin: 0; padding: 5px">
            <span class="col-2" style=" text-align: left; padding-left:0; padding-right: 0"> 
                <button class="btn btn-outline-warning" aria-current="page" id="contactButton" 
                    style="background:rgb(255,255,255,50%); font-family: 'Times New Roman', serif; font-size: 14px; text-align: center; color: darkred; margin: 0;padding: 2px 5px 2px 5px;"
                    type="button" data-bs-toggle="offcanvas" data-bs-target="#contactTab" 
                    onmouseover="backgroundChange('contactButton','#ffc107')"
                    onmouseout="backgroundChange('contactButton','rgb(255,255,255,50%)')"
                    onclick="getContacts()"
                    aria-controls="offcanvasRight">${langMatrix.get("contacts")}
                </button>  
            </span>
            <span class="col" style="padding-left:0; padding-right: 0"></span>
            <span class="col-7" style="padding-left:0; padding-right: 0;text-align: right">
                <span  style="font-family: 'Times New Roman', serif; font-size: 14px; color: chocolate;text-shadow: -1px -1px 0 #f1f1f1,
                1px -1px 0 #f1f1f1,
                -1px  1px 0 #f1f1f1,
                1px  1px 0 #f1f1f1,
                0 -1px 0 #f1f1f1,
                0  1px 0 #f1f1f1,
                -1px  0 0 #f1f1f1,
                1px  0 0 #f1f1f1;padding-left:0; padding-right: 0">${langMatrix.get("destination")}:</span>      
                <span class="btn-group-horizontal" role="group" aria-label="commun group" style="margin-left: 5px; text-align: right">
                    <input type="radio" class="btn-check" name="news-choice"  id="commun-choice1" autoComplete="off" checked>
                    <label class="btn btn-outline-warning" style="padding: 2px 5px 2px 5px; text-align:center; font-size: 14px; color: darkred" for="commun-choice1" onclick="menuFunc3110('${uuidUser}', '${name}')">${localMenu.get(3101)}</label>
                    <input type="radio" class="btn-check" name="news-choice"  id="commun-choice2" autoComplete="off" >
                    <label class="btn btn-outline-warning" style="padding: 2px 5px 2px 5px; text-align:center; font-size: 14px; color: darkred" for="commun-choice2" onclick="menuFunc3120()">${localMenu.get(3102)} </label>
                </span>
            </span>        
        </div>   
      
    <div class="offcanvas offcanvas-end" data-bs-scroll="true" tabindex="-1" id="contactTab" style="width: 290px"
     aria-labelledby="contactTab">
        <div class="offcanvas-header">
            <h5 class="offcanvas-title" id="contactTabLabel">${langMatrix.get("contacts")}</h5>
        <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="Close"></button>
        </div>
        <div class="offcanvas-body" style="padding:5px 5px 5px 10px; text-align: left; font-size: 10px" id="contactTabForm">${globalTexts.get(3109)}
        </div>
    </div>
    <div id="form-place" style="padding:0;margin:0"></div></div>
`;
    drawNewsCounts();
    menuFunc3110(uuidUser, name, attention);
    await getContacts();
}

function menuFunc3110(uuidUser, name, attention) {
    document.getElementById("commun-title").innerHTML = globalTexts.get(3101);
    let pictureUrl = URL.createObjectURL(defaultPhotos.borderImage);
    let temp = `
    <form class="form-group" style="margin:5px; text-align: center" id="messageForm">
    <div class="container-fluid row mh-100 no-gutters" style="padding:0;margin:0">        
        <div class="col" style="min-width: 95%; padding:0;margin:15px 1% 0 2%; font-family: 'Times New Roman', serif; font-size: 16px;">
        <div class="accordion" style="            
             --bs-accordion-btn-bg: rgba(255,255,255,1);
             --bs-accordion-bg: rgba(255,255,255,0.75); 
             --bs-accordion-active-bg: #eaecbd;  
             --bs-accordion-btn-focus-box-shadow: 0 0 0 0.25rem #eddca8; padding-top: 4px" id="messageAccord" >
        <div class="accordion-item">
            <div class="accordion-header">
               <button class="accordion-button" style="padding-bottom:8px; padding-top:8px; color: darkred;text-align: center" type="button" data-bs-toggle="collapse" data-bs-target="#collapseReceiver" aria-expanded="true" aria-controls="collapseReceiver">
                ${langMatrix.get("receiver")}
                </button>
            </div>
            <div id="collapseReceiver" class="accordion-collapse collapse show" data-bs-parent="#messageAccord">
                <div class="accordion-body" style="padding: 0 5px 16px 10px">
                    <div class="container-fluid row mh-100 no-gutters">
                    <label for="sendingTo" style="color: chocolate; padding-top: 5px">${langMatrix.get("whom")}</label>
                        <textarea style="margin-left:4%; width:95%" rows="2" cols="50" class="form-control" type="text" id="sendingTo" name="sendingTo" placeholder="${globalTexts.get(3112)}"></textarea>
                        <button id="contactCarouselButton" class="btn btn-outline-warning" style="margin: 10px 0 0 36%; width:28%; color: darkred" type="button" style="background:rgb(255,255,255,50%); font-family: 'Times New Roman', serif; font-size: 14px; text-align: center; color: darkred; margin: 12px 0 0 0;padding: 2px 5px 2px 5px;"
                            onmouseover="backgroundChange('contactCarouselButton','#ffc107')" onmouseout="backgroundChange('contactCarouselButton','rgb(255,255,255,50%)')"  data-bs-toggle="modal" data-bs-target="#selectWhom" onclick="drawSelectContact()">${langMatrix.get("carousel")}</button>     
                        <div class="modal fade" id="selectWhom" tabindex="-1" aria-labelledby="selectContacts" aria-hidden="true">
                            <div class="modal-dialog modal-dialog-centered" style="min-width:70%">
                                <div class="modal-content">
                                    <div class="modal-header" style="background-color:#eaecbd;">
                                        <div class="modal-title" id="selectContacts" style="color: darkred; text-align: center">${globalTexts.get(3113)}</div>
                                    </div>
                                    <div class="modal-body" style="margin-top: 20px">        
                                        <div id="contactCarouselPlace"  style="justify-content: center; display:flex"></div>
                                    </div>
                                    <div class="modal-footer">
        <button type="button" class="btn btn-outline-warning" id="acceptReceiversButton" onmouseover="backgroundChange('acceptReceiversButton','#ffc107')" onmouseout="backgroundChange('acceptReceiversButton','rgb(255,255,255,50%)')" data-bs-dismiss="modal" onclick="selectAddressList()">${langMatrix.get("select")}</button>
        <button type="button" class="btn btn-outline-warning" id="declineReceiversButton" onmouseover="backgroundChange('declineReceiversButton','#ffc107')" onmouseout="backgroundChange('declineReceiversButton','rgb(255,255,255,50%)')" data-bs-dismiss="modal" aria-label="Close">${langMatrix.get("cansel")}</button>
                                    </div>
                                </div>
                            </div>
                        </div>
                        
                        <label for="chooseCategory" style="color: chocolate; padding-top: 5px">${langMatrix.get("category")}</label>
                        <select class="form-select" style="margin-left: 20%; width: 60%" id="chooseCategory" aria-label="chooseCategory">            
                            <option value="PRIVATE" selected>${globalMenu.get(1400)}</option>`
    if (mainUser.role === "LINKED_USER" || mainUser.role === "VIP" || mainUser.role === "ADMIN") temp += `<option value="FAMILY">${globalMenu.get(1300)}</option>`
    if (mainUser.role === "ADMIN") temp += `<option value="SYSTEM">${globalMenu.get(1100)}</option>                
                            <option value="COMMON">${globalMenu.get(1200)}</option>`
    temp += `</select></div></div></div></div>
        <div class="accordion-item">
            <div class="accordion-header">
                <button class="accordion-button collapsed" style="padding-bottom:8px; padding-top:8px; color: darkred;text-align: center" type="button" data-bs-toggle="collapse" data-bs-target="#collapseMessage" aria-expanded="false" aria-controls="collapseMessage">
                    ${langMatrix.get("message")}
                </button>
            </div>
            <div id="collapseMessage" class="accordion-collapse collapse" data-bs-parent="#messageAccord">
                <div class="accordion-body" style="padding: 0 5px 16px 10px">
                    <label for="subjectCreat" style="color: chocolate; padding-top: 5px">${langMatrix.get("subject")}</label>
                    <input class="form-control" type="text" id="subjectCreat" name="subjectCreat" placeholder="${globalTexts.get(3103)}">            
                    <label for="sendingText" style="color: chocolate; padding-top: 5px">${langMatrix.get("message")}</label>
                    <textarea rows="5" cols="50" class="form-control" type="text" id="sendingText" name="sendingText" placeholder="${globalTexts.get(3104)}"></textarea>
                    </div></div></div>
        <div class="accordion-item">
            <div class="accordion-header">
               <button class="accordion-button collapsed" style="padding-bottom:8px; padding-top:8px; color: darkred;text-align: center" type="button" data-bs-toggle="collapse" data-bs-target="#collapseLocals" aria-expanded="false" aria-controls="collapseLocals">
                ${globalTexts.get(3105)}
                </button>
            </div>
            <div id="collapseLocals" class="accordion-collapse collapse" data-bs-parent="#messageAccord">
                <div class="accordion-body" style="padding-right: 5px;padding-left: 10px">
                    <div style="margin: 0 5% 0 5%; align-content: center; align-items: center">
                        <button id="addAlternateButton" class="btn btn-outline-warning" style="color: darkred" type="button" style="background:rgb(255,255,255,50%); font-family: 'Times New Roman', serif; font-size: 14px; text-align: center; color: darkred; margin: 12px 0 0 0;padding: 2px 5px 2px 5px;"
                            onmouseover="backgroundChange('addAlternateButton','#ffc107')" onmouseout="backgroundChange('addAlternateButton','rgb(255,255,255,50%)')"  data-bs-toggle="modal" data-bs-target="#selectAlternate" onclick="saveIfExist(activeAlt,0)">${langMatrix.get("add")}</button>     
                        <div class="modal fade" id="selectAlternate" tabindex="-1" aria-labelledby="selectLangAlter" aria-hidden="true">
                            <div class="modal-dialog modal-dialog-centered">
                                <div class="modal-content">
                                    <div class="modal-header" style="background-color:#eaecbd;">
                                        <div class="modal-title" id="selectLangAlter" style="color: darkred; text-align: center">${globalTexts.get(3106)}</div>
                                    </div>
                                    <div class="modal-body">        
                                        <div id="selectAlterMenu"></div>
                                    </div>
                                    <div class="modal-footer">
        <button type="button" id="acceptAlternateButton" class="btn btn-outline-warning" onmouseover="backgroundChange('acceptAlternateButton','#ffc107')" onmouseout="backgroundChange('acceptAlternateButton','rgb(255,255,255,50%)')" data-bs-dismiss="modal" onclick="addAlternate(0,true)">${langMatrix.get("add")}</button>
        <button type="button" id="declineAlternateButton" class="btn btn-outline-warning" onmouseover="backgroundChange('declineAlternateButton','#ffc107')" onmouseout="backgroundChange('declineAlternateButton','rgb(255,255,255,50%)')" data-bs-dismiss="modal" aria-label="Close">${langMatrix.get("cansel")}</button>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div id="alternateMessage"></div>
                    </div>
                </div>
            </div>
        </div>
        <div class="accordion-item">
            <div class="accordion-header">
               <button class="accordion-button collapsed" style="padding-bottom:8px; padding-top:8px; color: darkred;text-align: center" type="button" data-bs-toggle="collapse" data-bs-target="#collapsePicture" aria-expanded="false" aria-controls="collapsePicture">
                ${globalTexts.get(5)}
                </button>
            </div>
            <div id="collapsePicture" class="accordion-collapse collapse" data-bs-parent="#messageAccord">
                <div class="accordion-body" style="padding-right: 5px;padding-left: 10px">
                    <div class="card" id="messageCard" style="max-height:700px; align-items:center; border:0; margin: 0">
                     <div class="container-fluid row">
                     <span class="col-10" style="text-align: center;padding: 12px 0 0 18%" >
                        <label for="news" id="label_news" style="display:inline-block; border: 1px solid #000000; border-radius: 4px; cursor: pointer; background-color: RGB(255,255,255,90%);padding:4px; color: grey;" >${globalTexts.get(6)}</label>
                        <input class="form-control" type="file" id="news" name="news" accept="image/*" style="display:none" onchange="selectInputImage('news', 600,600)" >
                    </span>
                    <span class="col" style="text-align: left; align-content: center">
                        <button type="button" class="btn btn-outline-danger" style="padding: 3px" onclick="removeEntered('news')">X</button>
                    </span>
                    </div>
                    <div id="imageDefault_news" style="align-content: center; align-items: center; text-align: center; min-height:300px; min-width: 300px">
                    <img style="max-width: 95% ;max-height:40vh;" id="pictureDef_news" src=${pictureUrl} class="card-img-top" alt="${globalTexts.get(3)}">
                    <div class="card-img-overlay" style="margin-top:40px">
                        <div class="card-text" style="margin-top: 100px">${globalTexts.get(3)}</div>
                    </div>                   
                    </div>
                    <div class="card-body" style="text-align: center; padding: 0">                        
                        <div id="canvasBlock_news" hidden="hidden" style="align-content: center; align-items: center; text-align: center; min-height:300px; min-width: 300px" > 
                        <div style="padding-top:5px; color: chocolate;">${globalTexts.get(4)}</div>
                        <canvas  style="max-width: 95% ;max-height:40vh;" id="canvas_news"></canvas>
                        </div>
                    </div>                  
                    </div>
                </div>
            </div>
        </div>
        </div>
    </div>
    </div>
    <button id="submitButton" class="btn btn-outline-warning" type="button" style="background:rgb(255,255,255,50%); font-family: 'Times New Roman', serif; font-size: 18px; text-align: center; color: darkred; margin: 12px 0 0 0;padding: 2px 5px 2px 5px;"
onmouseover="backgroundChange('submitButton','#ffc107')" onmouseout="backgroundChange('submitButton','rgb(255,255,255,50%)')" onclick="submitMessage('${uuidUser}','${attention}')">${langMatrix.get("send")}</button>     
    
    </form>
    </div>
    <button id="attentionInput"  data-bs-toggle="modal" data-bs-target="#nooby" hidden="hidden"></button>     
      
    <div class="modal fade" id="nooby" tabindex="-1" aria-hidden="true">
                            <div class="modal-dialog modal-dialog-centered" style="min-width:70%">
                                <div class="modal-content">
                                    <div class="modal-header" style="background-color:#eaecbd;">
                                        <div class="modal-title" style="color: darkred; text-align: center">${globalTexts.get(3115)}</div>
                                    </div>
                                    <div class="modal-body">        
                                        <div style="text-align: center">${globalTexts.get(3116)}</div>
                                    </div>
                                     <div class="modal-footer">
        <button type="button" class="btn btn-outline-warning" onmouseover="backgroundChange('declineAlternateButton','#ffc107')" onmouseout="backgroundChange('declineAlternateButton','rgb(255,255,255,50%)')" data-bs-dismiss="modal" aria-label="Close">${langMatrix.get("cansel")}</button>
                                    </div>
                                </div>
                            </div></div>
    <div id="resultListCreateMessage"></div>
`

    URL.revokeObjectURL(defaultPhotos.borderImage);
    document.getElementById("form-place").innerHTML = temp;
    if (uuidUser !== undefined && uuidUser !== "undefined" && uuidUser !== null && name !== undefined) {
        document.getElementById(`sendingTo`).value = name;
        document.getElementById(`sendingTo`).disabled = true;
        document.getElementById(`chooseCategory`).disabled = true;
        document.getElementById(`contactCarouselButton`).hidden = true;
    }
    drawSelectForm();
}

function drawSelectContact() {
    const el = document.getElementById('sendingTo');
    for (let singleContact of contacts.values()) {
        if (document.getElementById(`car${singleContact.externId}`) !== null) document.getElementById(`car${singleContact.externId}`).checked = false;
    }
    if (el.value !== null) {
        let checked = getContactsByString(el.value);
        for (let checkedElement of checked) {
            if (document.getElementById(`car${checkedElement}`) !== undefined && document.getElementById(`car${checkedElement}`) !== null) document.getElementById(`car${checkedElement}`).checked = true;
        }
    }
}

function drawContactCarousel() {
    console.log(contacts.size);
    if (contacts.size !== 0) {
        let temp = ``;
        let defaultPhoto = URL.createObjectURL(defaultPhotos.person);
        for (let contactListElement of contacts.values()) {
            let tempImg;
            if (contactListElement.img === "") tempImg = defaultPhoto; else tempImg = URL.createObjectURL(contactListElement.img);
            temp += `<div class="card" style="height:110px; align-items:center;min-width:80px; max-width: 80px; border:0; margin: 0; padding: 0">
                    <div class="card-title" style="margin: 0;font-size: 14px; width:72px; max-height:21px; overflow-x:auto; color: darkred">${(contactListElement.preferContactName) ? contactListElement.nameContact : contactListElement.name}</div>
                        <div style="width: 55px; height:55px; align-items:center;justify-content: center; display: flex;"><img src="${tempImg}" id="carImg${contactListElement.externId}" style="max-height:60px; min-width:40px; max-width:60px" class="img-fluid rounded-start rounded-end" alt="tytPhoto"></div>           
                    <div class="form-check form-switch">   
                        <input class="form-check-input" type="checkbox" name="car${contactListElement.externId}" id="car${contactListElement.externId}">
                        </div></div>`;
            if (contactListElement.img !== "") URL.revokeObjectURL(contactListElement.img);
        }
        URL.revokeObjectURL(defaultPhotos.person);
        document.getElementById("contactCarouselPlace").innerHTML = `<div class="card-group row row-cols-1 row-cols-md-2 g-4">` + temp + `</div>`;
    } else document.getElementById("contactCarouselPlace").innerHTML = globalTexts.get(3109);
}

function drawSelectForm() {
    let temp = `
        <label for="chooseAlternate" style="color: chocolate; padding-top: 5px">${globalTexts.get(3107)}</label>
        <select class="form-select" id="chooseAlternate" aria-label="chooseAlternate">`
    for (let i = 0; i < localisation.length; i++) {
        if (localisation[i].name !== currentLang && (alternateLanguish.get(localisation[i].name.toUpperCase()) === undefined || alternateLanguish.get(localisation[i].name.toUpperCase()) === null)) temp += `<option value="${localisation[i].name.toUpperCase()}">${localisation[i].value}</option>`
    }
    temp += `</select>`;
    document.getElementById("selectAlterMenu").innerHTML = temp;
    console.log(alternateLanguish);
}

function selectAddressList() {
    activeAddressList = [];
    let temp = ``;
    for (let singleContact of contacts.values()) {
        if (document.getElementById(`car${singleContact.externId}`) !== null
            && document.getElementById(`car${singleContact.externId}`).checked === true) {
            activeAddressList.push(singleContact.externId);
            if (temp === ``) temp += singleContact.name; else temp += `, ` + singleContact.name;
        }
    }
    document.getElementById("sendingTo").value = temp;
}

function saveIfExist(prev, choice) {
    if (prev !== '' && prev !== `undefined`
        && document.getElementById("chooseAlternate") !== undefined
        && document.getElementById("chooseAlternate") !== null) {
        console.log(prev)
        backgroundChange(`altLoc${prev}`, 'rgb(255,255,255,50%)')
        if (choice === 0)
            alternateLanguish.set(prev, {
                localisation: prev,
                subject: document.getElementById("subjectCreatAlter").value,
                textInfo: document.getElementById("sendingTextAlter").value
            }); else alternateLanguish.set(prev, {
            localisation: prev,
            name: document.getElementById("nameAlter").value,
            shortInfo: document.getElementById("shortInfoAlter").value,
            info: document.getElementById("infoAlter").value
        });
    }
}

function addAlternate(choice, handle) {
    let lang;
    if (handle) lang = document.getElementById("chooseAlternate").value;
    else {
        lang = alternateLanguish.keys().next().value;
        activeAlt = lang;
    }
    let temp;
    if (choice === 0) temp = `
        <label for="subjectCreatAlter" style="color: chocolate; padding-top: 5px">${langMatrix.get("subject")}</label>
        <input class="form-control" type="text" id="subjectCreatAlter" name="subjectCreatAlter"
           placeholder="${globalTexts.get(3103) + lang}">
        <label for="sendingTextAlter" style="color: chocolate; padding-top: 5px">${langMatrix.get("message")}</label>
        <textarea rows="5" cols="50" class="form-control" type="text" id="sendingTextAlter" name="sendingTextAlter"
                  placeholder="${globalTexts.get(3104)}"></textarea>`;
    else temp = `
        <label for="nameAlter" style="color: darkred; padding-top: 5px">${globalTexts.get(3133)}</label>
        <input class="form-control" type="text" id="nameAlter" name="nameAlter" value="" required>
        <label for="shortInfoAlter" style="color: darkred; margin-top:20px; padding-top: 5px">${globalTexts.get(3119)}</label>
        <textarea rows="2" cols="50" class="form-control" type="text" id="shortInfoAlter" name="shortInfoAlter"></textarea>
        <label for="infoAlter" style="min-width:300px;color: darkred; text-align:center; padding-top: 5px; justify-content: center; display: flex;">${globalTexts.get(3120)}</label>
        <textarea rows="5" cols="50" class="form-control"  style="min-width:300px;" type="text" id="infoAlter" name="infoAlter"></textarea>`;
    document.getElementById("alternateMessage").innerHTML = temp + `
        <button id="removeActiveAlternate" class="btn btn-outline-warning" style="color: darkred; margin-top:12px" type="button" style="background:rgb(255,255,255,50%); font-family: 'Times New Roman', serif; font-size: 14px; text-align: center; color: darkred; margin: 12px 0 0 0;padding: 2px 5px 2px 5px;"
                            onmouseover="backgroundChange('removeActiveAlternate','#ffc107')" onmouseout="backgroundChange('removeActiveAlternate','rgb(255,255,255,50%)')" onclick="removeAlternate(${choice})">${langMatrix.get("remove")}</button>     
    <div id="pagLoc" style="color: chocolate; margin-top: 12px"></div>      
    `
    if (handle) {
        alternateLanguish.set(lang, '');
        creatLocPagination(lang, choice);
    } else {
        creatLocPagination(lang, choice);
        getAlternate(lang, lang, choice, false);
    }
    drawSelectForm()
}

function removeAlternate(choice) {
    alternateLanguish.delete(activeAlt);
    let lang = true;
    for (let langElement of alternateLanguish.keys()) {
        creatLocPagination(langElement, choice);
        activeAlt = langElement;
        if (choice === 0) {
            document.getElementById("subjectCreatAlter").value = alternateLanguish.get(langElement).subject;
            document.getElementById("sendingTextAlter").value = alternateLanguish.get(langElement).textInfo;
        } else {
            document.getElementById("nameAlter").value = alternateLanguish.get(langElement).name;
            document.getElementById("shortInfoAlter").value = alternateLanguish.get(langElement).shortInfo;
            document.getElementById("infoAlter").value = alternateLanguish.get(langElement).info;
        }
        lang = false;
        break;
    }
    drawSelectForm();
    if (lang) {
        document.getElementById("alternateMessage").innerHTML = null;
        activeAlt = '';
    }
}

function getAlternate(prev, loc, choice, handle) {
    if (handle) saveIfExist(prev, choice);
    if (choice === 0) {
        document.getElementById("subjectCreatAlter").value = alternateLanguish.get(loc).subject;
        document.getElementById("sendingTextAlter").value = alternateLanguish.get(loc).textInfo;
    } else {
        document.getElementById("nameAlter").value = alternateLanguish.get(loc).name;
        document.getElementById("shortInfoAlter").value = alternateLanguish.get(loc).shortInfo;
        document.getElementById("infoAlter").value = alternateLanguish.get(loc).info;
    }
    // if (prev !== '' && prev !== 'undefined')
    backgroundChange(`altLoc${prev}`, 'rgb(255,255,255,50%)');
    creatLocPagination(loc, choice);
}

function creatLocPagination(lang, choice) {
    let tempPagLoc = `
        <div>${globalTexts.get(3108)}</div>
        <nav aria-label="LocNavigation">
            <ul class="pagination" style="max-width: 150px; overflow-x: auto">`
    for (let locOf of alternateLanguish.keys()) {
        tempPagLoc += ` <li class="page-item">
                                <button class="btn btn-outline-warning" style="color: darkred" id="altLoc${locOf}" type="button" onclick="getAlternate('${lang}','${locOf}',${choice},true)">${locOf}</button>
        </li>`
    }
    tempPagLoc += `</ul></nav>`
    document.getElementById("pagLoc").innerHTML = tempPagLoc;
    if (document.getElementById(`altLoc${lang}`) !== null) backgroundChange(`altLoc${lang}`, '#ffc107');
    activeAlt = lang;
}

function menuFunc3120() {
    document.getElementById("commun-title").innerHTML = globalTexts.get(3102);

    let pictureUrl = URL.createObjectURL(defaultPhotos.groundTrees);
    let temp = `<div style="background: url(${pictureUrl}) repeat; height:80%">${globalTexts.get(2)}
 </div>
`
    URL.revokeObjectURL(defaultPhotos.groundTrees);
    document.getElementById("form-place").innerHTML = temp;
}

async function getContacts() {
    let i = 0;
    await fetch(endPoints.get('contacts') + "/get", {
        method: "GET",
        headers: {}
    }).then(response => response.json()).then(contactsFetch => {
        let contactList = [];
        if (contactsFetch !== null && !contactsFetch.isEmpty) {
            contactsFetch.forEach(contact => {
                    let fetchData = {
                        uuid: contact.uuid,
                        name: contact.name,
                        info: contact.info,
                        shortInfo: contact.shortInfo,
                        ownerID: contact.ownerID,
                        externId: contact.personUuid,
                        linkPersonUuid: contact.linkPersonUuid,
                        contactPhoto: contact.contactPhoto,
                        birthday: contact.birthday,
                        preferContactName: contact.preferContactName,
                        preferContactBirthday: contact.preferContactBirthday,
                        preferContactPhoto: contact.preferContactPhoto,
                        preferContactPhone: contact.preferContactPhone,
                        preferContactEmail: contact.preferContactEmail,
                        primePhoto: contact.primePhoto,
                        relation: contact.relation,
                        localisation: contact.localisation,
                        personLocalisation: contact.personLocalisation,
                        specify: contact.specify,
                        email: contact.email,
                        phone: contact.phone,
                        emailContact: contact.emailContact,
                        phoneContact: contact.phoneContact,
                        nameContact: contact.nameContact,
                        birthdayContact: contact.birthdayContact,
                        existLocalisation: contact.existLocalisation,
                        secretLevelBirthday: contact.secretLevelBirthday,
                        secretLevelPhoto: contact.secretLevelPhoto,
                        secretLevelPhone: contact.secretLevelPhone,
                        secretLevelEmail: contact.secretLevelEmail,
                        online: contact.online,
                        lastOnline: contact.lastOnline,
                        change: contact.change,
                        img: ``,
                        primePhotoText: ``
                    }
                    i += 1;
                    contactList.push(fetchData);
                }
            )
        }
        return contactList;
    }).then(contactList => {
        console.log("Contacts is loaded");
        console.log("Кол-во контактов: ", i);
        console.log("Kонтакты: ", contactList);
        let tempUuids = [];
        let tempAdd = [];
        for (let j = 0; j < i; j++) {
            tempUuids.push(contactList[j].externId);
            let con = contacts.get(contactList[j].externId);
            if (con === undefined || con === null || contactList[j].change) {
                con = contactList[j];
                tempAdd.push(con);
            }
            if (con.img !== ``) contactList[j].img = con.img;
            contacts.set(contactList[j].externId, contactList[j]);
        }
        if (i < contacts.size) {
            console.log("some contacts are go away");
            let removeContact = [];
            for (let personUuid of contacts.keys()) {
                if (!tempUuids.includes(personUuid)) removeContact.push(personUuid);
            }
            for (let removeContactElement of removeContact) {
                contacts.delete(removeContactElement);
            }
        }
        if (i !== 0 && document.getElementById("contactTabForm") !== undefined
            && document.getElementById("contactTabForm") !== null) drawContactCards(i, contactList);
        else if (i === 0 && document.getElementById("contactTabForm") !== null) document.getElementById("contactTabForm").innerHTML = globalTexts.get(3109);
        if (document.getElementById("contactCarouselPlace") !== undefined && document.getElementById("contactCarouselPlace") !== null) drawContactCarousel();
        return tempAdd;
    }).then(updateCon => {
        console.log(updateCon);
        for (let updateConElement of updateCon) {
            console.log(updateConElement.relation >= updateConElement.secretLevelPhoto);
            if (updateConElement.contactPhoto && updateConElement.preferContactPhoto)
                loadPicture(endPoints.get("contactPhoto") + "/get/" + updateConElement.externId)
                    .then(r => {
                        updateConElement.img = r;
                        updateContactPhoto(updateConElement.externId, updateConElement.img)
                    })
            else if (!updateConElement.preferContactPhoto && updateConElement.primePhoto && updateConElement.relation >= updateConElement.secretLevelPhoto)
                loadPicture(endPoints.get("contactPhoto") + "/getPrivate/" + updateConElement.externId + "/" + updateConElement.linkPersonUuid).then(r => {
                    updateConElement.img = r;
                    updateContactPhoto(updateConElement.externId, updateConElement.img)
                });

        }
    });
}

function updateContactPhoto(personId, updateImj) {
    if (updateImj !== null) {
        let image = URL.createObjectURL(updateImj);
        if (document.getElementById("contactTabForm") !== undefined
            && document.getElementById("contactTabForm") !== null) {
            document.getElementById(`contact_image${personId}`).src = image;
        }
        if (document.getElementById("contactCarouselPlace") !== undefined
            && document.getElementById("contactCarouselPlace") !== null) {
            document.getElementById(`carImg${personId}`).src = image;
        }
        URL.revokeObjectURL(updateImj);
    }
}

function drawContactCards(i, contactList) {
    let temp1 = "";
    let activeContacts = [];
    let passiveContacts = [];
    let activeUser = 0;
    contactList.forEach(x => {
        if (x.online) {
            activeContacts.push(x);
            activeUser++;
        } else passiveContacts.push(x);

    });
    if ((i - activeUser) > 1) passiveContacts.sort((x, y) => (new Date(y.lastOnline)) - new Date(x.lastOnline));
    let defaultPerson = URL.createObjectURL(defaultPhotos.person);
    if (activeUser > 0) {
        let circle = URL.createObjectURL(defaultPhotos.greenCircle);
        temp1 += drawContact(activeContacts, defaultPerson, circle, true);
        URL.revokeObjectURL(defaultPhotos.greenCircle);
    }
    if (i - activeUser > 0) {
        let circle = URL.createObjectURL(defaultPhotos.blackCircle);
        temp1 += drawContact(passiveContacts, defaultPerson, circle, false);
        URL.revokeObjectURL(defaultPhotos.blackCircle);
    }
    URL.revokeObjectURL(defaultPhotos.person);
    document.getElementById("contactTabForm").innerHTML = temp1;
}

function drawContact(contactList, defaultPhoto, circle, active) {
    let temp = '';
    for (let contactListElement of contactList) {
        let tempImg;
        console.log(contactListElement.img)
        if (contactListElement.img === "") {
            tempImg = defaultPhoto;
        } else tempImg = URL.createObjectURL(contactListElement.img);
        temp += `<button style="border-color: rgb(0,0,0,0); background-color: rgb(0,0,0,0)" onclick="editContact('${contactListElement.externId}')">
                    <div class="card" style="vertical-align:middle; height:110px; min-width:100px; width: 250px; margin: 0; padding: 0">
                    <div class="row g-0 no-gutters" style="vertical-align:middle; align-items:center; height:100px;">
                        <div class="col-1">
                            <img src="${circle}" class="img-fluid" style="width: 25px; margin-right: 3px;margin-left: 3px"  alt="tytCircle">                                               
                        </div>
                        <div class="col-4" style="padding: 3px 0 3px 5px">
                            <img src="${tempImg}" id="contact_image${contactListElement.externId}"  style="max-height:60px; min-width:40px" class="img-fluid rounded-start" alt="tytPhoto">                    
                            <div style="min-width:80px;font-size: 13px;font-style: italic; color:chocolate">${contactListElement.specify}</div> 
                        </div>
                        <div class="col" style="vertical-align: top">
                            <div class="card-body" style="text-align: center;padding: 5px">
                                <div class="card-title" style="max-width:133px; max-height:24px; overflow:auto; margin: 0;font-size: 16px; color: darkred">${(contactListElement.preferContactName) ? contactListElement.nameContact : contactListElement.name}</div>
                                <div class="card-text" style="max-width:133px; max-height:40px;font-size: 12px; overflow:auto">${contactListElement.shortInfo}</div>
                                <hr style="color:#a12121; width: 70%; margin:3px 0 3px 15%">`
        if (active) temp += `<div>${globalTexts.get(3110)}</div>`;
        else {
            let timeDate = new Date(contactListElement.lastOnline);
            temp += `<div>${globalTexts.get(3111)}:</div>
                      <div style="font-size:12px; color:darkred;font-style: italic">${getTime(timeDate)}&nbsp;&nbsp;${getDate(timeDate)}</div>`;
        }
        temp += ` </div></div></div></div></button>`;
        if (contactListElement.img !== "") URL.revokeObjectURL(contactListElement.img);
    }
    return temp;
}

function editContact(externID) {
    activeAlt = '';
    alternateLanguish.clear();
    let contact = contacts.get(externID);

    let tempImg;
    tempContact = {
        name: contact.name,
        info: contact.info,
        uuid: contact.uuid,
        shortInfo: contact.shortInfo,
        ownerID: contact.ownerID,
        personUuid: contact.externId,
        linkPersonUuid: contact.linkPersonUuid,
        contactPhoto: contact.contactPhoto,
        birthday: contact.birthday,
        preferContactPhoto: contact.preferContactPhoto,
        preferContactPhone: false,
        preferContactEmail: false,
        preferContactBirthday: false,
        preferContactName: false,
        primePhoto: contact.primePhoto,
        relation: contact.relation,
        localisation: contact.localisation,
        personLocalisation: contact.personLocalisation,
        email: contact.email,
        phone: contact.phone,
        emailContact: contact.emailContact,
        phoneContact: contact.phoneContact,
        nameContact: contact.nameContact,
        birthdayContact: contact.birthdayContact,
        existLocalisation: false,
        secretLevelBirthday: contact.secretLevelBirthday,
        secretLevelPhoto: contact.secretLevelPhoto,
        secretLevelPhone: contact.secretLevelPhone,
        secretLevelEmail: contact.secretLevelEmail,
        lastOnline: contact.lastOnline,
        change: true,
        img: (contact.preferContactPhoto) ? "" : contact.img,
        imgContact: (contact.preferContactPhoto) ? contact.img : ""
    }
    let labelBirthdayButton = langMatrix.get("origin");
    let labelPhotoButton = (contact.preferContactPhoto) ? langMatrix.get("contact") : langMatrix.get("origin");
    let labelPhoneButton = langMatrix.get("origin");
    let labelEmailButton = langMatrix.get("origin");
    let labelNameButton = langMatrix.get("origin");
    let labelLocalButton = langMatrix.get("no");
    let labelBirthday = 2103;
    let labelPhoto = (contact.preferContactPhoto) ? 3125 : 3124;
    let labelPhone = 3128;
    let labelEmail = 3126;
    let labelName = 3132;
    let textOver = "";
    if ((contact.preferContactPhoto && !contact.contactPhoto) || (!contact.preferContactPhoto && !contact.primePhoto)) textOver = globalTexts.get(3);
    else if (!contact.preferContactPhoto && contact.primePhoto && contact.relation < contact.secretLevelPhoto) textOver = globalTexts.get(8);
    let back = URL.createObjectURL(defaultPhotos.groundTrees)
    if (contact.img === "") tempImg = URL.createObjectURL(defaultPhotos.person); else tempImg = URL.createObjectURL(contact.img);
    document.getElementById("mainPanel").innerHTML = `<div class="main_title">${globalTexts.get(3117)}</div>
    <div style="height: 84vh; max-width:100%; margin-top: 20px; font-size: 16px; overflow-x: auto; background: url('${back}') repeat">
    <div class="container-fluid row mh-100 no-gutters def">
    <div class="col-5" style="padding: 3px 2% 3px 3%; align-items:center; max-width: 400px;text-align:center; margin-top: 20px">
            <div id="labelPhoto" style="color: chocolate;">${globalTexts.get(labelPhoto)}</div>
            <div class="card" style="border:0; margin-top: 5%; margin-bottom:5%; height:170px; justify-content: center; align-items:center; display: flex;" id="imageDefault_contact">
            <img src="${tempImg}" id="pictureDef_contact" style="max-height:190px" class="img-fluid rounded-start rounded-end" alt="tytPhoto">                    
            <div class="card-img-overlay def" style="color:white; align-content:center;margin-top:-6%;" id="defTextOver">${textOver}</div>   
            </div>
            <div class="image_place" id="canvasBlock_contact" hidden="hidden" > 
                        <canvas  style="max-width: 95% ;max-height:170px;" class="img-fluid rounded-start rounded-end" id="canvas_contact"></canvas>
            </div>
            <div class="container-fluid row def" id="contact_labelPhoto" style="margin-top:12px; margin-left:5%">
                     <span class="col-10 def" style="text-align: center" >
                        <label for="contact" id="label_contact" style="height:56px;overflow:auto;" class="label_change">${globalTexts.get(6)}</label>
                        <input class="form-control" type="file" id="contact" name="contact" accept="image/*" style="display:none" onchange="selectInputImage('contact', 200,200)" >
                    </span>
                    <span class="col-1 def" style="text-align: left; height:46px; align-content: center">
                        <button type="button" class="btn btn-outline-danger" style="padding: 3px" onclick="removeEntered('contact')">X</button>
                    </span>
            </div>
        </div>
        <div class="col-1 def" style="width: 5%"></div>
        <div class="col-6 def" style="min-width: 120px; text-align: center">        
            <label for="contact_labelName" id="labelName" style="color: darkred; padding-top: 5px">${globalTexts.get(labelName)}</label>
            <input class="form-control" type="text" id="contact_labelName" name="contact_labelName" value="${contact.name}" required disabled>
            <div style="font-style: italic; color:green">${contact.specify}</div>
            <label for="contact_labelBirthday" id="labelBirthday" style="color: darkred; padding-top: 5px" >${globalTexts.get(labelBirthday)}</label>
            <input class="form-control" type="date" id="contact_labelBirthday" name="contact_labelBirthday" value="${getDateToFull(new Date(contact.birthday))}" disabled>
            <label for="contactShortText" style="color: darkred; margin-top:20px; padding-top: 5px">${globalTexts.get(3119)}</label>
            <textarea rows="2" cols="50" class="form-control" type="text" id="contactShortText" name="contactShortText">${contact.shortInfo}</textarea>
        </div>
    </div>
    <label for="contactText" style="min-width:300px;color: darkred; text-align:center; padding-top: 5px; justify-content: center; display: flex;">${globalTexts.get(3120)}</label>
    <textarea rows="5" cols="50" class="form-control"  style="min-width:300px;" type="text" id="contactText" name="contactText">${contact.info}</textarea>
    <div class="accordion" style="min-width:300px; margin: 5px 0 5px 0; --bs-accordion-active-bg: #eaecbd;  --bs-accordion-btn-focus-box-shadow: 0 0 0 0.25rem rgb(234 212 101 / 25%); padding-top: 4px" id="accordionContact" >
        <div class="accordion-item">
            <h2 class="accordion-header">
               <button class="accordion-button collapsed" style="padding-bottom:8px; padding-top:8px; color: darkred;text-align: center" type="button" data-bs-toggle="collapse" data-bs-target="#collapsePreferContact" aria-expanded="true" aria-controls="collapsePreferContact">
                ${globalTexts.get(3123)}
                </button>
            </h2>
            <div id="collapsePreferContact" class="accordion-collapse collapse" data-bs-parent="#accordionContact">
                <div class="accordion-body" style="padding-right: 5px;padding-left: 10px">
                    <div class="container-fluid row mh-100 no-gutters">                        
        <div class="col-4" style="text-align: center">
            <label for="prefer_labelName" style="color: chocolate;font-style: italic;font-size: 14px">${langMatrix.get("name")}</label>
            <div style="margin-bottom:5px;justify-content: center; display: flex;"><button type="button" class="btn btn-outline-warning" style="background:rgb(255,255,255,50%);width:90px; padding:2px 3px 2px 3px; color: black" id="prefer_labelName" name="prefer_labelName" 
                    onmouseover="backgroundChange('prefer_labelName','#ffc107')"
                    onmouseout="backgroundChange('prefer_labelName','rgb(255,255,255,50%)')" 
                    onclick="changeOrigin('labelName')">${labelNameButton}</button></div>
            <label for="prefer_labelBirthday" style="color: chocolate;font-style: italic;font-size: 14px">${globalTexts.get(3131)}</label>
            <div style="margin-bottom:5px;justify-content: center; display: flex;"><button type="button" class="btn btn-outline-warning" style="background:rgb(255,255,255,50%); width:90px; padding:2px 3px 2px 3px;color: black" id="prefer_labelBirthday" name="prefer_labelBirthday" 
                    onmouseover="backgroundChange('prefer_labelBirthday','#ffc107')"
                    onmouseout="backgroundChange('prefer_labelBirthday','rgb(255,255,255,50%)')" 
                    onclick="changeOrigin('labelBirthday')">${labelBirthdayButton}</button></div></div>
        <div class="col-4" style="text-align: center">
            <label for="prefer_labelPhone" style="color: chocolate;font-style: italic;font-size: 14px">${langMatrix.get("phone")}</label>
            <div style="margin-bottom:5px;justify-content: center; display: flex;"><button type="button" class="btn btn-outline-warning" style="background:rgb(255,255,255,50%);width:90px; padding:2px 3px 2px 3px;color: black" id="prefer_labelPhone" name="prefer_labelPhone" 
                    onmouseover="backgroundChange('prefer_labelPhone','#ffc107')"
                    onmouseout="backgroundChange('prefer_labelPhone','rgb(255,255,255,50%)')" 
                    onclick="changeOrigin('labelPhone')">${labelPhoneButton}</button></div>
            <label for="prefer_labelEmail" style="color: chocolate;font-style: italic;font-size: 14px">${langMatrix.get("email")}</label>
            <div style="margin-bottom:5px;justify-content: center; display: flex;"><button type="button" class="btn btn-outline-warning" style="background:rgb(255,255,255,50%); width:90px; padding:2px 3px 2px 3px;color: black" id="prefer_labelEmail" name="prefer_labelEmail" 
                    onmouseover="backgroundChange('prefer_labelEmail','#ffc107')"
                    onmouseout="backgroundChange('prefer_labelEmail','rgb(255,255,255,50%)')" 
                    onclick="changeOrigin('labelEmail')">${labelEmailButton}</button></div>
        </div>
        <div class="col-4" style="text-align: center">
            <label for="prefer_labelPhoto" style="color: chocolate;font-style: italic;font-size: 14px">${langMatrix.get("photo")}</label>
            <div style="margin-bottom:5px;justify-content: center; display: flex;"><button type="button" class="btn btn-outline-warning" style="background:rgb(255,255,255,50%); width:90px; padding:2px 3px 2px 3px;color: black" id="prefer_labelPhoto" name="prefer_labelPhoto" 
                    onmouseover="backgroundChange('prefer_labelPhoto','#ffc107')"
                    onmouseout="backgroundChange('prefer_labelPhoto','rgb(255,255,255,50%)')" 
                    onclick="changeOrigin('labelPhoto')">${labelPhotoButton}</button></div>                        
            <label for="prefer_labelLocal" style="color: chocolate;font-style: italic;font-size: 14px">${globalTexts.get(3130)}</label>
            <div style="margin-bottom:5px;justify-content: center; display: flex;"><button type="button" class="btn btn-outline-warning" style="background:rgb(255,255,255,50%); width:90px; padding:2px 3px 2px 3px;color: black" id="prefer_labelLocal" name="prefer_labelLocal" 
                    onmouseover="backgroundChange('prefer_labelLocal','#ffc107')"
                    onmouseout="backgroundChange('prefer_labelLocal','rgb(255,255,255,50%)')" 
                    onclick="changeExistLocal()">${labelLocalButton}</button></div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <div class="accordion-item">
            <h2 class="accordion-header">
                <button class="accordion-button collapsed" style="padding-bottom:8px; padding-top:8px; color: darkred;text-align: center" type="button" data-bs-toggle="collapse" data-bs-target="#collapseContactContact" aria-expanded="false" aria-controls="collapseContactContact">
                    ${globalTexts.get(2110)}
                </button>
            </h2>
            <div id="collapseContactContact" class="accordion-collapse collapse" data-bs-parent="#accordionContact">
                <div class="accordion-body" style="padding: 3px">                    
                        <div class="container-fluid row mh-100 no-gutters">
        <div id="labelEmail" style="text-align:center;" >${globalTexts.get(labelEmail)}</div>
        <input class="form-control" type="text" id="contact_labelEmail" name="contactEmail" value="${contact.email}" disabled>
        <div id="labelPhone" style="text-align:center;" >${globalTexts.get(labelPhone)}</div>
        <input class="form-control" type="text" id="contact_labelPhone" name="contactPhone" value="${contact.phone}" disabled>                        
                        </div>                     
                </div>
            </div>
        </div>
        <div class="accordion-item" id="alterLocal" hidden="hidden">
            <h2 class="accordion-header">
                <button class="accordion-button collapsed" style="padding-bottom:8px; padding-top:8px; color: darkred;text-align: center" type="button" data-bs-toggle="collapse" data-bs-target="#collapseLocalContact" aria-expanded="false" aria-controls="collapseLocalContact">
                   ${globalTexts.get(3105)}
                </button>
            </h2>
            <div id="collapseLocalContact" class="accordion-collapse collapse" data-bs-parent="#accordionContact">
                <div class="accordion-body" style="align-items:center; text-align:center; padding: 3px">
                    <div style="margin: 0 5% 0 5%; align-content: center; align-items: center">
                        <button id="addAlternateButton" class="btn btn-outline-warning" style="color: darkred" type="button" style="background:rgb(255,255,255,50%); font-family: 'Times New Roman', serif; font-size: 14px; text-align: center; color: darkred; margin: 12px 0 0 0;padding: 2px 5px 2px 5px;"
                            onmouseover="backgroundChange('addAlternateButton','#ffc107')" onmouseout="backgroundChange('addAlternateButton','rgb(255,255,255,50%)')"  data-bs-toggle="modal" data-bs-target="#selectAlternate" onclick="saveIfExist(activeAlt,1)">${langMatrix.get("add")}</button>     
                        <div class="modal fade" id="selectAlternate" tabindex="-1" aria-labelledby="selectLangAlter" aria-hidden="true">
                            <div class="modal-dialog modal-dialog-centered">
                                <div class="modal-content">
                                    <div class="modal-header" style="background-color:#eaecbd;">
                                        <div class="modal-title" id="selectLangAlter" style="color: darkred; text-align: center">${globalTexts.get(3106)}</div>
                                    </div>
                                    <div class="modal-body">        
                                        <div id="selectAlterMenu"></div>
                                    </div>
                                    <div class="modal-footer">
        <button type="button" id="acceptAlternateButton" class="btn btn-outline-warning" onmouseover="backgroundChange('acceptAlternateButton','#ffc107')" onmouseout="backgroundChange('acceptAlternateButton','rgb(255,255,255,50%)')" data-bs-dismiss="modal" onclick="addAlternate(1,true)">${langMatrix.get("add")}</button>
        <button type="button" id="declineAlternateButton" class="btn btn-outline-warning" onmouseover="backgroundChange('declineAlternateButton','#ffc107')" onmouseout="backgroundChange('declineAlternateButton','rgb(255,255,255,50%)')" data-bs-dismiss="modal" aria-label="Close">${langMatrix.get("cansel")}</button>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div id="alternateMessage"></div>
                    </div>                           
                </div>
            </div>
        </div>
        </div>
         <div class="container-fluid row mh-100 no-gutters" style="margin:12px 0 12px 0;">    
            <div class="col-4" style="justify-content: center; display: flex;"><button type="button" class="btn btn-outline-warning" style="background:rgb(255,255,255,50%);padding-bottom:2px; padding-top:2px;" id="removeContact" name="removeContact" 
                    onmouseover="backgroundChange('removeContact','#ffc107')"
                    onmouseout="backgroundChange('removeContact','rgb(255,255,255,50%)')" 
                     data-bs-toggle="modal" data-bs-target="#selectToFullRemove">${langMatrix.get("remove")}</button></div>
            <div class="col-4" style="justify-content: center; display: flex;"><button type="button" class="btn btn-outline-warning" style="background:rgb(255,255,255,50%);padding-bottom:2px; padding-top:2px;" id="acceptEditContact" name="accepteditContact" 
                    onmouseover="backgroundChange('acceptEditContact','#ffc107')"
                    onmouseout="backgroundChange('acceptEditContact','rgb(255,255,255,50%)')" 
                    onclick="submitEditContact()">${langMatrix.get("edit")}</button></div>
            <div class="col-4" style="justify-content: center; display: flex;"><button type="button" class="btn btn-outline-warning" style="background:rgb(255,255,255,50%);padding-bottom:2px; padding-top:2px;" id="exitContact" name="exitContact" 
                    onmouseover="backgroundChange('exitContact','#ffc107')"
                    onmouseout="backgroundChange('exitContact','rgb(255,255,255,50%)')" 
                    onclick="menuFunc3100()">${langMatrix.get("logoutFront")}</button></div>
         </div>    
         <div class="modal fade" id="selectToFullRemove" tabindex="-1" aria-labelledby="attentionToRemove" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header">
                        <div class="modal-title" id="attentionToRemove" style="color: darkred; text-align: center">${langMatrix.get("attention")}</div>
                    </div>
                    <div class="modal-body">${globalTexts.get(3135)}</div>
                    <div class="modal-footer">
        <button type="button" class="btn btn-outline-danger" data-bs-dismiss="modal" onclick="removeContact()">${langMatrix.get("remove")}</button>
        <button type="button" class="btn btn-outline-success" data-bs-dismiss="modal" aria-label="Close">${langMatrix.get("cansel")}</button>
                    </div>
                </div>
            </div>
        </div>   
</div>         
`
    URL.revokeObjectURL(defaultPhotos.groundTrees);
    if (contact.img === "") URL.revokeObjectURL(defaultPhotos.person); else URL.revokeObjectURL(contact.img);
    if (contact.preferContactBirthday) changeOrigin("labelBirthday");
    if (!contact.preferContactPhoto) document.getElementById("contact_labelPhoto").hidden = true;
    if (contact.preferContactPhone) changeOrigin("labelPhone");
    if (contact.preferContactEmail) changeOrigin("labelEmail");
    if (contact.preferContactName) changeOrigin("labelName");
    if (contact.existLocalisation) {
        document.getElementById(`prefer_labelLocal`).disabled = true;
        fetch(endPoints.get('contacts') + "/getLocals/" + externID, {
            method: 'GET',
        })
            .then(r => r.json())
            .then(list => {
                if (list !== null) list.forEach(local => {
                    alternateLanguish.set(local.localisation, {
                        name: local.name,
                        shortInfo: local.shortInfo,
                        info: local.info,
                        localisation: local.localisation
                    })
                })
            })
            .then(() => {
                changeExistLocal();
                addAlternate(1, false)
            })
        document.getElementById(`prefer_labelLocal`).disabled = false;
    }

}

function changeExistLocal() {
    tempContact.existLocalisation = !tempContact.existLocalisation;
    document.getElementById(`prefer_labelLocal`).innerHTML = (tempContact.existLocalisation) ? langMatrix.get("yes") : langMatrix.get("no");
    drawSelectForm();
    document.getElementById("alterLocal").hidden = !tempContact.existLocalisation;
}

function changeOrigin(label) {
    let textNum;
    let prefer;
    switch (label) {
        case "labelEmail": {
            tempContact.preferContactEmail = !tempContact.preferContactEmail;
            prefer = tempContact.preferContactEmail
            textNum = (prefer) ? 3127 : 3126;
            if (prefer) document.getElementById(`contact_labelEmail`).value = tempContact.emailContact; else document.getElementById(`contact_labelEmail`).value = tempContact.email;
            break;
        }
        case "labelPhone": {
            tempContact.preferContactPhone = !tempContact.preferContactPhone;
            prefer = tempContact.preferContactPhone
            textNum = (prefer) ? 3129 : 3128;
            if (prefer) document.getElementById(`contact_labelPhone`).value = tempContact.phoneContact; else document.getElementById(`contact_labelEmail`).value = tempContact.phone;
            break;
        }
        case "labelBirthday": {
            tempContact.preferContactBirthday = !tempContact.preferContactBirthday;
            prefer = tempContact.preferContactBirthday
            textNum = (prefer) ? 2103 : 2103;
            if (prefer) document.getElementById(`contact_labelBirthday`).value = getDateToFull(new Date(tempContact.birthdayContact)); else document.getElementById(`contact_labelBirthday`).value = getDateToFull(new Date(tempContact.birthday));
            break;
        }
        case "labelName": {
            tempContact.preferContactName = !tempContact.preferContactName;
            prefer = tempContact.preferContactName
            textNum = (prefer) ? 3133 : 3132;
            if (prefer) document.getElementById(`contact_labelName`).value = tempContact.nameContact; else document.getElementById(`contact_labelName`).value = tempContact.name;
            break;
        }
        default : {
            tempContact.preferContactPhoto = !tempContact.preferContactPhoto;
            prefer = tempContact.preferContactPhoto
            textNum = (prefer) ? 3125 : 3124;
            let imageBlock = document.getElementById(`imageDefault_contact`);
            let canvasBlock = document.getElementById(`canvasBlock_contact`);
            let pictureDef = document.getElementById(`pictureDef_contact`);
            document.getElementById("contact_labelPhoto").hidden = !tempContact.preferContactPhoto;
            document.getElementById("defTextOver").innerHTML = ``;
            if (tempContact.preferContactPhoto) {
                if (tempContact.imgContact !== ``) {
                    pictureDef.src = URL.createObjectURL(tempContact.imgContact);
                    URL.revokeObjectURL(tempContact.imgContact);
                } else if (tempContact.img !== ``) {
                    pictureDef.src = URL.createObjectURL(tempContact.img);
                    URL.revokeObjectURL(tempContact.img);
                }
                if (document.getElementById(`contact`).files[0] !== undefined && document.getElementById(`contact`).files[0] !== null) {
                    imageBlock.hidden = true;
                    canvasBlock.hidden = false;
                } else {
                    canvasBlock.hidden = true;
                    imageBlock.hidden = false;
                }
            } else {
                imageBlock.hidden = false;
                canvasBlock.hidden = true;
                if (tempContact.img !== ``) {
                    pictureDef.src = URL.createObjectURL(tempContact.img);
                    URL.revokeObjectURL(tempContact.img);
                } else {
                    pictureDef.src = URL.createObjectURL(defaultPhotos.person);
                    URL.revokeObjectURL(defaultPhotos.person);
                    if (!tempContact.primePhoto) {
                        document.getElementById("defTextOver").innerHTML = globalTexts.get(3)
                    } else if (tempContact.relation < tempContact.secretLevelPhoto) {
                        document.getElementById("defTextOver").innerHTML = globalTexts.get(8)
                    } else {
                        document.getElementById("defTextOver").innerHTML = langMatrix.get("loading");
                        loadPicture(endPoints.get("contactPhoto") + "/getPrivate/" + tempContact.personUuid + "/" + tempContact.linkPersonUuid)
                            .then(r => {
                                tempContact.img = r;
                                pictureDef.src = URL.createObjectURL(r);
                                URL.revokeObjectURL(r);
                                document.getElementById("defTextOver").innerHTML = ``;
                            }).catch(() => document.getElementById("defTextOver").innerHTML = globalTexts.get(9));
                    }
                }
            }
        }
    }

    document.getElementById(label).innerHTML = globalTexts.get(textNum);
    document.getElementById(`prefer_${label}`).innerHTML = prefer ? langMatrix.get("contact") : langMatrix.get("origin");
    document.getElementById(`contact_${label}`).disabled = !prefer
}

function removeContact() {
    let jsonData = JSON.stringify(tempContact);
    fetch(endPoints.get('contacts') + "/remove", {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: jsonData,
    }).then(() => getDialogFrame("menuFunc3100()", langMatrix.get("success"), globalTexts.get(3136)));
}

function submitEditContact() {
    tempContact.info = document.getElementById("contactText").value;
    tempContact.shortInfo = document.getElementById("contactShortText").value;
    if (tempContact.preferContactName) tempContact.name = document.getElementById("contact_labelName").value;
    if (tempContact.preferContactBirthday) tempContact.birthday = document.getElementById("contact_labelBirthday").value;
    if (tempContact.preferContactEmail) tempContact.email = document.getElementById("contact_labelEmail").value;
    if (tempContact.preferContactPhone) tempContact.phone = document.getElementById("contact_labelPhone").value;
    let fetchData = [tempContact];
    let toRemove = false
    let editStat;
    if (tempContact.preferContactPhoto&&getExistToProfileMember("contact")) tempContact.contactPhoto = true;
    else if (!tempContact.preferContactPhoto) {
        if (tempContact.contactPhoto === true) toRemove = true;
        tempContact.contactPhoto = false;
    }
    if (tempContact.existLocalisation && alternateLanguish.size > 0) {
        saveIfExist(activeAlt, 1);
        alternateLanguish.forEach(x => fetchData.push(x));
    }
    let jsonData = JSON.stringify(fetchData);

    fetch(endPoints.get('contacts') + "/edit", {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: jsonData,
        // }).then(async status => {
        //     document.getElementById("resultListCreateContact").innerHTML = await status.text();
    }).then(() => {
        if (tempContact.preferContactPhoto) {
            if (getExistToProfileMember("contact")) dropBlobToServer(document.getElementById("canvas_contact"), "contact", null, tempContact.personUuid)
                .then(() => {
                    editStat = true;
                    resultEdit(true);
                })
                .catch(() => console.log("save contact photo error"));
            else editStat = false;
        } else if (toRemove) {
            fetch(endPoints.get("contactPhoto") + "/remove/" + tempContact.personUuid)
                .then(() => {
                    editStat = true;
                    resultEdit(true);
                })
                .catch(() => console.log("remove contact photo error"));
        } else editStat = false;
    }).then(() => {
        if (editStat === undefined) resultEdit(); else if (!editStat) resultEdit(false);
    })
        .catch(() => {
            getDialogFrame("menuFunc3100()", langMatrix.get("failure"), globalTexts.get(3138));
            console.log("failure")
        });
}

function resultEdit(result) {
    let statusText = globalTexts.get(3137);
    if (tempContact.preferContactPhoto) {
        if (result === undefined) statusText += "<br>" + globalTexts.get(3141);
        else if (result) statusText += "<br>" + globalTexts.get(3139);
        else statusText += "<br>" + globalTexts.get(3140);

    } else if (result === undefined) statusText += "<br>" + globalTexts.get(3144) + ".<br>" + globalTexts.get(3143);
    else if (result) statusText += "<br>" + globalTexts.get(3142) + ".<br>" + globalTexts.get(3143);
    else statusText += "<br>" + globalTexts.get(3143);
    console.log("success")
    getDialogFrame("menuFunc3100()", langMatrix.get("success"),
        statusText);
}

function getContactsByString(str) {
    let addresses = str.split(",");
    let clearNames = [];
    for (let address of addresses) {
        clearNames.push(address.trim());
    }
    let checkList = [];
    for (let con of contacts.values())
        if (clearNames.includes(con.name)) {
            checkList.push(con.externId);
            clearNames = clearNames.filter(x => x !== con.name);
        }
    return checkList;
}

function submitMessage(uuidUser, attention) {
    const form = document.getElementById('messageForm');
    saveIfExist(activeAlt, 0);
    let alt = [];
    let sendTo = [];
    if (uuidUser !== undefined && uuidUser !== null && uuidUser !== "undefined") sendTo.push(uuidUser);
    else if (form.elements.sendingTo.value !== null) {
        let checkedList = getContactsByString(form.elements.sendingTo.value);
        if (checkedList.length === activeAddressList.length && activeAddressList.length > 0) sendTo = activeAddressList;
        else if (activeAddressList.length > 0) sendTo = checkedList;
        else if (mainUser.role !== "ADMIN" && mainUser.role !== "MANAGER") {
            document.getElementById(`attentionInput`).click();
            return;
        }
    }
    alternateLanguish.forEach(x => alt.push(x));
    console.log(alt);
    let formData = {
        subject: form.elements.subjectCreat.value,
        textInfo: form.elements.sendingText.value,
        letterLocals: (alt.length !== 0) ? alt : null,
        externId: null,
        attention: null,
        addressList: sendTo,
        category: form.elements.chooseCategory.value,
        existPrimePhoto: (document.getElementById("news").files[0] !== undefined && document.getElementById("news").files[0] !== null)
    }
    let url = endPoints.get('newsPrivate') + "/send"
    if (attention === "LINK" || attention === "CONTACT" || attention === "VOTING") {
        formData.externId = uuidUser;
        formData.attention = attention;
        url = endPoints.get('newsPrivate') + "/answer";
    }
    const jsonData = JSON.stringify(formData);
    fetch(url, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: jsonData,
    }).then(r => r.text())
        .then((imgUrl) => {
            if (getExistToProfileMember("news")
                && imgUrl !== null && imgUrl !== '') {
                let category = document.getElementById("chooseCategory").value;
                dropBlobToServer(document.getElementById("canvas_news"), "news", category, imgUrl)
            }
            // else document.getElementById("resultSaveNewsPhoto").innerHTML = 'News photo not selected!';
        })
        .then(() => {
            console.log("dialog Success");
            getDialogFrame(`menuFunc3100()`, langMatrix.get("success"), globalTexts.get(3114))
        })
        .catch(() => document.getElementById("resultListCreateMessage").innerHTML = "Letter is corrupt");
}

function addContactBySearch(a) {
    fetch(endPoints.get('newsPrivate') + "/contact/request/" + a + "/" + currentLang.toUpperCase(), {
        method: 'GET',
    }).then(status => status.text()).then(r => {
        getDialogFrame(`menuFunc2200()`, globalTexts.get(2169), r)
    });
}