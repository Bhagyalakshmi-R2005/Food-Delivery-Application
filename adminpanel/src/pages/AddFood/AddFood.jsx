import React, { useState } from 'react';
import { assets } from '../../assets/assets';
import { toast } from 'react-toastify';
import { addFood } from '../../services/foodService';
const AddFood = () => {
  const [image, setImage] = useState(false);
  const [data, setData] = useState({
    name: "",
    description: "",
    price: "",
    category: "Biryani"
  });

  const onChangeHandler = (event) => {
    const name = event.target.name;
    const value = event.target.value;
    setData(data => ({ ...data, [name]: value }));
  }
  const onsubmitHandler = async (event) => {
    event.preventDefault();
    if (!image) {
      toast.error('Please select an image.');
      return;
    }

    try {
      await addFood(data, image);
      toast.success("Food Added Successfully");
      setData({
        name: "",
        description: "",
        price: "",
        category: "Biryani"
      });
      setImage(null);
    }
    catch (error) {
      console.error(error);
      const errorMessage = error.response?.data?.message || "Food Add Failed";
      toast.error(errorMessage);
    }

  }
  return (
    <div className="container-fluid mt-2">
      <div className="row" style={{ minHeight: '85vh' }}>
        <div className="card col-md-6 h-100">
          <div className="card-body">
            <h2 className="mb-4">Add Food</h2>
            <form onSubmit={onsubmitHandler}>
              <div className="mb-3">
                <label htmlFor="image" className="form-label">
                  <img src={image ? URL.createObjectURL(image) : assets.download} alt="" width={98} />
                </label>
                <input type="file" className="form-control" id="image" required hidden onChange={(e) => setImage(e.target.files[0])} />
              </div>
              <div className="mb-3">
                <label htmlFor="name" className="form-label">Name</label>
                <input type="text" placeholder='Chicken Biryani' className="form-control" id="name" required name='name' onChange={onChangeHandler} value={data.name} />
              </div>

              <div className="mb-3">
                <label htmlFor="description" className="form-label">Description</label>
                <textarea className="form-control" id="description" rows="5" placeholder='Write Content here....' required name='description' onChange={onChangeHandler} value={data.description}></textarea>
              </div>

              <div className="mb-3">
                <label htmlFor="category" className="form-label">Category</label>
                <select name="category" id="category" className='form-control' onChange={onChangeHandler} value={data.category}>
                  <option value="Biryani">Biryani</option>
                  <option value="Cake">Cake</option>
                  <option value="Rolls">Rolls</option>
                  <option value="Pizza">Pizza</option>
                  <option value="Pasta">Pasta</option>
                  <option value="Burger">Burger</option>
                  <option value="Noodles">Noodles</option>
                  <option value="Salad">Salad</option>
                  <option value="Ice Cream">Ice Cream</option>
                </select>
              </div>
              <div className="mb-3">
                <label htmlFor="price" className="form-label">Price</label>
                <input type="number" className='form-control' placeholder='₹200' id="price" name='price' onChange={onChangeHandler} value={data.price} />
              </div>
              <button type="submit" className="btn btn-primary">Save</button>
            </form>
          </div>
        </div>
      </div>
    </div>
  )
}

export default AddFood;